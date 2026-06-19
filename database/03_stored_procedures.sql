/* Creates all the stored procedures used by the application.
   The Java code calls these procedures instead of writing SQL directly which
   keeps the database logic in one place and prevents SQL injection.
   CREATE OR ALTER means this script can be run multiple times without errors.
   Run this script after 02_create_tables.sql. */

USE RentalDress;
GO

/* Returns all dresses that are currently AVAILABLE filtered by type, size and color.
   Passing NULL for any filter means we don't filter on that column so all values are returned. */
CREATE OR ALTER PROCEDURE dbo.usp_SearchAvailableDresses
    @DesignType NVARCHAR(100) = NULL,
    @Size       INT           = NULL,
    @Color      NVARCHAR(50)  = NULL
    AS
BEGIN
    SET NOCOUNT ON;

SELECT
    d.DressId,
    d.Barcode,
    dt.TypeName,
    d.Size,
    d.Color,
    ds.Code        AS StatusCode,
    ds.Name        AS StatusName,
    d.TimesRented,
    d.MaxRentals,
    dt.RentalPrice,
    dt.CleaningFee,
    dt.Deposit
FROM dbo.Dress AS d
         INNER JOIN dbo.DressType   AS dt ON dt.DressTypeId   = d.DressTypeId
         INNER JOIN dbo.DressStatus AS ds ON ds.DressStatusId = d.DressStatusId
WHERE ds.Code = 'AVAILABLE'
  AND dt.TypeName = COALESCE(@DesignType, dt.TypeName)
  AND d.Size      = COALESCE(@Size,       d.Size)
  AND d.Color     = COALESCE(@Color,      d.Color)
ORDER BY dt.TypeName, d.Size, d.Color;
END
GO

/* Returns every dress in the database regardless of status.
   Used by the Overview tab to show the full list of dresses. */
CREATE OR ALTER PROCEDURE dbo.usp_GetAllDresses
    AS
BEGIN
    SET NOCOUNT ON;

SELECT
    d.DressId,
    d.Barcode,
    dt.TypeName,
    d.Size,
    d.Color,
    ds.Code        AS StatusCode,
    ds.Name        AS StatusName,
    d.TimesRented,
    d.MaxRentals,
    dt.RentalPrice,
    dt.CleaningFee,
    dt.Deposit
FROM dbo.Dress AS d
         INNER JOIN dbo.DressType   AS dt ON dt.DressTypeId   = d.DressTypeId
         INNER JOIN dbo.DressStatus AS ds ON ds.DressStatusId = d.DressStatusId
ORDER BY ds.Name, dt.TypeName, d.Barcode;
END
GO

/* Returns all dress types from the database.
   Used to populate the type filter dropdown on the booking screen. */
CREATE OR ALTER PROCEDURE dbo.usp_GetDressTypes
    AS
BEGIN
    SET NOCOUNT ON;

SELECT
    dt.DressTypeId,
    dt.TypeName,
    dt.RentalPrice,
    dt.CleaningFee,
    dt.Deposit
FROM dbo.DressType AS dt
ORDER BY dt.TypeName;
END
GO

/* Searches for customers whose name or phone number contains the search term.
   Used on screen 3 of the booking wizard to find an existing customer. */
CREATE OR ALTER PROCEDURE dbo.usp_SearchCustomers
    @SearchTerm NVARCHAR(100)
    AS
BEGIN
    SET NOCOUNT ON;

SELECT
    c.CustomerId,
    c.Name,
    c.Phone,
    c.Email
FROM dbo.Customer AS c
WHERE c.Name  LIKE '%' + @SearchTerm + '%'
   OR c.Phone LIKE '%' + @SearchTerm + '%'
ORDER BY c.Name;
END
GO

/* Returns all customers from the database ordered by name. */
CREATE OR ALTER PROCEDURE dbo.usp_GetAllCustomers
    AS
BEGIN
    SET NOCOUNT ON;

SELECT
    c.CustomerId,
    c.Name,
    c.Phone,
    c.Email
FROM dbo.Customer AS c
ORDER BY c.Name;
END
GO

/* Creates a new customer and returns the new ID through an output parameter
   so the Java code knows which ID was assigned to the new customer. */
CREATE OR ALTER PROCEDURE dbo.usp_CreateCustomer
    @Name          NVARCHAR(100),
    @Phone         NVARCHAR(30),
    @Email         NVARCHAR(100) = NULL,
    @NewCustomerId INT OUTPUT
    AS
BEGIN
    SET NOCOUNT ON;

INSERT INTO dbo.Customer (Name, Phone, Email)
VALUES (@Name, @Phone, @Email);

SET @NewCustomerId = CAST(SCOPE_IDENTITY() AS INT);
END
GO

/* Creates a new booking for a dress. This is the most important procedure.
   It runs inside a transaction so that all three steps either succeed together or all fail together.
   Step 1: Check the dress is still AVAILABLE so two people cant book the same dress at the same time.
   Step 2: Insert the booking with status ACTIVE and copy the current prices onto the booking.
   Step 3: Update the dress status to RENTED and increase the rental count by 1.
   If anything goes wrong the whole transaction is rolled back and nothing is saved. */
CREATE OR ALTER PROCEDURE dbo.usp_CreateBooking
    @DressId         INT,
    @CustomerId      INT,
    @StartDate       DATE,
    @EndDate         DATE,
    @NumberOfPeriods INT,
    @RentalPrice     DECIMAL(10,2),
    @CleaningFee     DECIMAL(10,2),
    @Deposit         DECIMAL(10,2),
    @DepositPaid     BIT,
    @NewBookingId    INT OUTPUT
    AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

BEGIN TRY
BEGIN TRANSACTION;

        -- Step 1: Check the dress is AVAILABLE and lock the row so nobody else can book it at the same time
        DECLARE @StatusCode NVARCHAR(20);

SELECT @StatusCode = ds.Code
FROM dbo.Dress AS d WITH (UPDLOCK, HOLDLOCK)
            INNER JOIN dbo.DressStatus AS ds ON ds.DressStatusId = d.DressStatusId
WHERE d.DressId = @DressId;

IF @StatusCode IS NULL
            THROW 50001, 'Dress not found.', 1;

        IF @StatusCode <> 'AVAILABLE'
            THROW 50002, 'Dress is not available and cannot be booked.', 1;

        -- Step 2: Insert the booking with status ACTIVE
INSERT INTO dbo.Booking
(DressId, CustomerId, StartDate, EndDate, NumberOfPeriods,
 RentalPrice, CleaningFee, Deposit, DepositPaid, BookingStatusId)
VALUES
    (@DressId, @CustomerId, @StartDate, @EndDate, @NumberOfPeriods,
     @RentalPrice, @CleaningFee, @Deposit, @DepositPaid,
     (SELECT BookingStatusId FROM dbo.BookingStatus WHERE Code = 'ACTIVE'));

SET @NewBookingId = CAST(SCOPE_IDENTITY() AS INT);

        -- Step 3: Update the dress to RENTED and increase the rental count
UPDATE dbo.Dress
SET DressStatusId = (SELECT DressStatusId FROM dbo.DressStatus WHERE Code = 'RENTED'),
    TimesRented   = TimesRented + 1
WHERE DressId = @DressId;

COMMIT TRANSACTION;
END TRY
BEGIN CATCH
        -- If anything went wrong roll back everything so the database stays consistent
IF @@TRANCOUNT > 0
            ROLLBACK TRANSACTION;
        THROW;
END CATCH
END
GO

/* Registers the return of a dress.
   The booking must be ACTIVE otherwise an error is thrown.
   On success the booking is set to RETURNED and the dress is set to CLEANING
   so it must be cleaned before it can be rented again.
   Runs inside a transaction so both updates succeed or both fail. */
CREATE OR ALTER PROCEDURE dbo.usp_RegisterReturn
    @BookingId INT
    AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

BEGIN TRY
BEGIN TRANSACTION;

        DECLARE @DressId    INT;
        DECLARE @StatusCode NVARCHAR(20);

SELECT @DressId    = b.DressId,
       @StatusCode = bs.Code
FROM dbo.Booking AS b WITH (UPDLOCK, HOLDLOCK)
            INNER JOIN dbo.BookingStatus AS bs ON bs.BookingStatusId = b.BookingStatusId
WHERE b.BookingId = @BookingId;

IF @DressId IS NULL
            THROW 50003, 'Booking not found.', 1;

        IF @StatusCode <> 'ACTIVE'
            THROW 50004, 'Only an active booking can be returned.', 1;

        -- Update the booking status to RETURNED
UPDATE dbo.Booking
SET BookingStatusId = (SELECT BookingStatusId FROM dbo.BookingStatus WHERE Code = 'RETURNED')
WHERE BookingId = @BookingId;

-- Update the dress status to CLEANING so it gets cleaned before the next rental
UPDATE dbo.Dress
SET DressStatusId = (SELECT DressStatusId FROM dbo.DressStatus WHERE Code = 'CLEANING')
WHERE DressId = @DressId;

COMMIT TRANSACTION;
END TRY
BEGIN CATCH
IF @@TRANCOUNT > 0
            ROLLBACK TRANSACTION;
        THROW;
END CATCH
END
GO

/* Marks a dress as cleaned and sets it back to AVAILABLE.
   The dress must currently be in CLEANING status otherwise an error is thrown.
   This completes the full lifecycle: AVAILABLE -> RENTED -> CLEANING -> AVAILABLE. */
CREATE OR ALTER PROCEDURE dbo.usp_CompleteCleaning
    @DressId INT
    AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

BEGIN TRY
BEGIN TRANSACTION;

        DECLARE @StatusCode NVARCHAR(20);

SELECT @StatusCode = ds.Code
FROM dbo.Dress AS d WITH (UPDLOCK, HOLDLOCK)
            INNER JOIN dbo.DressStatus AS ds ON ds.DressStatusId = d.DressStatusId
WHERE d.DressId = @DressId;

IF @StatusCode IS NULL
            THROW 50005, 'Dress not found.', 1;

        IF @StatusCode <> 'CLEANING'
            THROW 50006, 'Only a dress that is being cleaned can be set to available.', 1;

        -- Set the dress back to AVAILABLE so it can be rented again
UPDATE dbo.Dress
SET DressStatusId = (SELECT DressStatusId FROM dbo.DressStatus WHERE Code = 'AVAILABLE')
WHERE DressId = @DressId;

COMMIT TRANSACTION;
END TRY
BEGIN CATCH
IF @@TRANCOUNT > 0
            ROLLBACK TRANSACTION;
        THROW;
END CATCH
END
GO

/* Returns all bookings that are currently ACTIVE.
   Used by the Returns tab to show which dresses can still be returned. */
CREATE OR ALTER PROCEDURE dbo.usp_GetActiveBookings
    AS
BEGIN
    SET NOCOUNT ON;

SELECT
    b.BookingId,
    b.StartDate,
    b.EndDate,
    b.NumberOfPeriods,
    b.RentalPrice,
    b.CleaningFee,
    b.Deposit,
    b.DepositPaid,
    bs.Code        AS BookingStatusCode,
    bs.Name        AS BookingStatusName,
    d.DressId,
    d.Barcode,
    dt.TypeName,
    d.Size,
    d.Color,
    c.CustomerId,
    c.Name         AS CustomerName,
    c.Phone        AS CustomerPhone
FROM dbo.Booking AS b
         INNER JOIN dbo.BookingStatus AS bs ON bs.BookingStatusId = b.BookingStatusId
         INNER JOIN dbo.Dress         AS d  ON d.DressId          = b.DressId
         INNER JOIN dbo.DressType     AS dt ON dt.DressTypeId     = d.DressTypeId
         INNER JOIN dbo.Customer      AS c  ON c.CustomerId       = b.CustomerId
WHERE bs.Code = 'ACTIVE'
ORDER BY b.StartDate, b.BookingId;
END
GO

/* Returns every booking in the database regardless of status.
   Used by the Overview tab to show the full booking history. */
CREATE OR ALTER PROCEDURE dbo.usp_GetAllBookings
    AS
BEGIN
    SET NOCOUNT ON;

SELECT
    b.BookingId,
    b.StartDate,
    b.EndDate,
    b.NumberOfPeriods,
    b.RentalPrice,
    b.CleaningFee,
    b.Deposit,
    b.DepositPaid,
    bs.Code        AS BookingStatusCode,
    bs.Name        AS BookingStatusName,
    d.DressId,
    d.Barcode,
    dt.TypeName,
    d.Size,
    d.Color,
    c.CustomerId,
    c.Name         AS CustomerName,
    c.Phone        AS CustomerPhone
FROM dbo.Booking AS b
         INNER JOIN dbo.BookingStatus AS bs ON bs.BookingStatusId = b.BookingStatusId
         INNER JOIN dbo.Dress         AS d  ON d.DressId          = b.DressId
         INNER JOIN dbo.DressType     AS dt ON dt.DressTypeId     = d.DressTypeId
         INNER JOIN dbo.Customer      AS c  ON c.CustomerId       = b.CustomerId
ORDER BY b.CreatedAt DESC, b.BookingId DESC;
END
GO

PRINT 'Stored procedures created.';
GO