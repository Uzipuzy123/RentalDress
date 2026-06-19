/* Inserts sample data into the database so the app has something to show on first launch.
   The script clears all tables first so it can be run again without causing duplicate errors.
   We always look up IDs using the Code column instead of hardcoding numbers like 1 or 2
   because SQL Server might assign different identity values each time.
   Run this script after 03_stored_procedures.sql. */

USE RentalDress;
GO

/* Clear all existing rows starting with child tables first to avoid foreign key errors. */
DELETE FROM dbo.Booking;
DELETE FROM dbo.Dress;
DELETE FROM dbo.Customer;
DELETE FROM dbo.DressType;
DELETE FROM dbo.BookingStatus;
DELETE FROM dbo.DressStatus;
GO

/* Insert the possible statuses a dress can have.
   Code is used by the Java code and Name is shown in the UI. */
INSERT INTO dbo.DressStatus (Code, Name) VALUES
    ('AVAILABLE', 'Available'),
    ('RENTED',    'Rented'),
    ('CLEANING',  'Cleaning'),
    ('SCRAPPED',  'Scrapped');

/* Insert the possible statuses a booking can have. */
INSERT INTO dbo.BookingStatus (Code, Name) VALUES
                                               ('ACTIVE',    'Active'),
                                               ('RETURNED',  'Returned'),
                                               ('CANCELLED', 'Cancelled');
GO

/* Insert the three dress types with their prices.
   The rental price is per Thursday to Monday period. */
INSERT INTO dbo.DressType (TypeName, RentalPrice, CleaningFee, Deposit) VALUES
    ('Classic bridal dress', 800.00, 200.00, 1500.00),
    ('Evening gown',         500.00, 150.00,  800.00),
    ('Cocktail dress',       350.00, 100.00,  500.00);
GO

/* Insert the physical dresses into the inventory.
   We use sub-queries to look up the correct DressTypeId and DressStatusId
   instead of hardcoding numbers so the script works regardless of what IDs were assigned. */
INSERT INTO dbo.Dress (Barcode, DressTypeId, Size, Color, DressStatusId, TimesRented)
VALUES
    ('BK-0042', (SELECT DressTypeId FROM dbo.DressType WHERE TypeName = 'Classic bridal dress'),
                38, 'White', (SELECT DressStatusId FROM dbo.DressStatus WHERE Code = 'AVAILABLE'), 4),
    ('BK-0017', (SELECT DressTypeId FROM dbo.DressType WHERE TypeName = 'Classic bridal dress'),
                38, 'Ivory', (SELECT DressStatusId FROM dbo.DressStatus WHERE Code = 'AVAILABLE'), 11),
    ('BK-0031', (SELECT DressTypeId FROM dbo.DressType WHERE TypeName = 'Classic bridal dress'),
                38, 'Cream', (SELECT DressStatusId FROM dbo.DressStatus WHERE Code = 'CLEANING'), 7),
    ('BK-0050', (SELECT DressTypeId FROM dbo.DressType WHERE TypeName = 'Classic bridal dress'),
                40, 'White', (SELECT DressStatusId FROM dbo.DressStatus WHERE Code = 'AVAILABLE'), 2),
    ('BK-0051', (SELECT DressTypeId FROM dbo.DressType WHERE TypeName = 'Classic bridal dress'),
                36, 'Ivory', (SELECT DressStatusId FROM dbo.DressStatus WHERE Code = 'AVAILABLE'), 0),
    ('EG-0010', (SELECT DressTypeId FROM dbo.DressType WHERE TypeName = 'Evening gown'),
                38, 'Black', (SELECT DressStatusId FROM dbo.DressStatus WHERE Code = 'AVAILABLE'), 5),
    ('EG-0011', (SELECT DressTypeId FROM dbo.DressType WHERE TypeName = 'Evening gown'),
                40, 'Navy',  (SELECT DressStatusId FROM dbo.DressStatus WHERE Code = 'AVAILABLE'), 3),
    ('CD-0007', (SELECT DressTypeId FROM dbo.DressType WHERE TypeName = 'Cocktail dress'),
                38, 'Red',   (SELECT DressStatusId FROM dbo.DressStatus WHERE Code = 'AVAILABLE'), 1),
    ('CD-0008', (SELECT DressTypeId FROM dbo.DressType WHERE TypeName = 'Cocktail dress'),
                36, 'Black', (SELECT DressStatusId FROM dbo.DressStatus WHERE Code = 'RENTED'), 9);
GO

/* Insert three sample customers. */
INSERT INTO dbo.Customer (Name, Phone, Email) VALUES
    ('Maria Hansen',  '12345678', 'maria.hansen@example.com'),
    ('John Smith',    '22223333', 'john.smith@example.com'),
    ('Sofia Nielsen', '44445555', 'sofia.nielsen@example.com');
GO

/* Insert one active booking so the Returns tab is not empty when the app first opens.
   CD-0008 is rented by Maria Hansen for one period from Thursday June 18 to Monday June 22 2026.
   The prices are copied from the Cocktail dress type at the time of booking. */
INSERT INTO dbo.Booking
    (DressId, CustomerId, StartDate, EndDate, NumberOfPeriods,
     RentalPrice, CleaningFee, Deposit, DepositPaid, BookingStatusId)
VALUES
    ((SELECT DressId    FROM dbo.Dress    WHERE Barcode = 'CD-0008'),
     (SELECT CustomerId FROM dbo.Customer WHERE Name    = 'Maria Hansen' AND Phone = '12345678'),
     '2026-06-18', '2026-06-22', 1,
     350.00, 100.00, 500.00, 1,
     (SELECT BookingStatusId FROM dbo.BookingStatus WHERE Code = 'ACTIVE'));
GO

PRINT 'Seed data inserted.';
GO

/* Quick check to confirm all the data was inserted correctly. */
SELECT (SELECT COUNT(*) FROM dbo.DressType) AS DressTypes,
       (SELECT COUNT(*) FROM dbo.Dress)     AS Dresses,
       (SELECT COUNT(*) FROM dbo.Customer)  AS Customers,
       (SELECT COUNT(*) FROM dbo.Booking)   AS Bookings;
GO