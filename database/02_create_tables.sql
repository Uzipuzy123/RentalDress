/* Creates all the tables needed for the RentalDress application.
   The tables must be dropped and recreated in the right order to respect foreign keys.
   Run this script after 01_create_database.sql. */

USE RentalDress;
GO

/* Drop tables in child-to-parent order so we can run this script again from scratch without errors. */
IF OBJECT_ID('dbo.Booking', 'U')       IS NOT NULL DROP TABLE dbo.Booking;
IF OBJECT_ID('dbo.Dress', 'U')         IS NOT NULL DROP TABLE dbo.Dress;
IF OBJECT_ID('dbo.DressType', 'U')     IS NOT NULL DROP TABLE dbo.DressType;
IF OBJECT_ID('dbo.Customer', 'U')      IS NOT NULL DROP TABLE dbo.Customer;
IF OBJECT_ID('dbo.DressStatus', 'U')   IS NOT NULL DROP TABLE dbo.DressStatus;
IF OBJECT_ID('dbo.BookingStatus', 'U') IS NOT NULL DROP TABLE dbo.BookingStatus;
GO

/* Lookup table for the possible statuses a dress can have.
   Code is the value stored in the database and used by the Java code.
   Name is the human readable text shown in the UI. */
CREATE TABLE dbo.DressStatus (
                                 DressStatusId INT IDENTITY(1,1) NOT NULL,
                                 Code          NVARCHAR(20)      NOT NULL,
                                 Name          NVARCHAR(50)      NOT NULL,
                                 CONSTRAINT PK_DressStatus       PRIMARY KEY (DressStatusId),
                                 CONSTRAINT UQ_DressStatus_Code  UNIQUE (Code)
);
GO

/* Lookup table for the possible statuses a booking can have. */
CREATE TABLE dbo.BookingStatus (
                                   BookingStatusId INT IDENTITY(1,1) NOT NULL,
                                   Code            NVARCHAR(20)      NOT NULL,
                                   Name            NVARCHAR(50)      NOT NULL,
                                   CONSTRAINT PK_BookingStatus      PRIMARY KEY (BookingStatusId),
                                   CONSTRAINT UQ_BookingStatus_Code UNIQUE (Code)
);
GO

/* Stores the different types of dresses and their prices.
   Prices are stored here because they apply to all dresses of the same type. */
CREATE TABLE dbo.DressType (
                               DressTypeId INT IDENTITY(1,1) NOT NULL,
                               TypeName    NVARCHAR(100)     NOT NULL,
                               RentalPrice DECIMAL(10,2)     NOT NULL,   -- price for one Thursday to Monday period
                               CleaningFee DECIMAL(10,2)     NOT NULL,   -- charged once per booking
                               Deposit     DECIMAL(10,2)     NOT NULL,   -- refundable deposit
                               CONSTRAINT PK_DressType      PRIMARY KEY (DressTypeId),
                               CONSTRAINT UQ_DressType_Name UNIQUE (TypeName),
                               CONSTRAINT CK_DressType_Prices CHECK (RentalPrice >= 0 AND CleaningFee >= 0 AND Deposit >= 0)
);
GO

/* Stores the customers of the shop. Email is optional. */
CREATE TABLE dbo.Customer (
                              CustomerId INT IDENTITY(1,1) NOT NULL,
                              Name       NVARCHAR(100)     NOT NULL,
                              Phone      NVARCHAR(30)      NOT NULL,
                              Email      NVARCHAR(100)     NULL,
                              CONSTRAINT PK_Customer PRIMARY KEY (CustomerId)
);
GO

/* Stores each physical dress in the shop's inventory.
   TimesRented and MaxRentals track how many times a dress has been rented
   and when it should be retired. */
CREATE TABLE dbo.Dress (
                           DressId       INT IDENTITY(1,1) NOT NULL,
                           Barcode       NVARCHAR(20)      NOT NULL,   -- unique identifier for example BK-0042
                           DressTypeId   INT               NOT NULL,
                           Size          INT               NOT NULL,
                           Color         NVARCHAR(50)      NOT NULL,
                           DressStatusId INT               NOT NULL,
                           TimesRented   INT               NOT NULL CONSTRAINT DF_Dress_TimesRented DEFAULT (0),
                           MaxRentals    INT               NOT NULL CONSTRAINT DF_Dress_MaxRentals  DEFAULT (15),
                           CONSTRAINT PK_Dress              PRIMARY KEY (DressId),
                           CONSTRAINT UQ_Dress_Barcode      UNIQUE (Barcode),
                           CONSTRAINT FK_Dress_DressType    FOREIGN KEY (DressTypeId)   REFERENCES dbo.DressType(DressTypeId),
                           CONSTRAINT FK_Dress_DressStatus  FOREIGN KEY (DressStatusId) REFERENCES dbo.DressStatus(DressStatusId),
                           CONSTRAINT CK_Dress_TimesRented  CHECK (TimesRented >= 0 AND TimesRented <= MaxRentals)
);
GO

/* Stores each booking of a dress by a customer.
   Prices are copied from the dress type at the time of booking so that
   future price changes do not affect existing bookings. */
CREATE TABLE dbo.Booking (
                             BookingId       INT IDENTITY(1,1) NOT NULL,
                             DressId         INT               NOT NULL,
                             CustomerId      INT               NOT NULL,
                             StartDate       DATE              NOT NULL,   -- always a Thursday
                             EndDate         DATE              NOT NULL,   -- always a Monday
                             NumberOfPeriods INT               NOT NULL CONSTRAINT DF_Booking_Periods     DEFAULT (1),
                             RentalPrice     DECIMAL(10,2)     NOT NULL,   -- price per period at the time of booking
                             CleaningFee     DECIMAL(10,2)     NOT NULL,
                             Deposit         DECIMAL(10,2)     NOT NULL,
                             DepositPaid     BIT               NOT NULL CONSTRAINT DF_Booking_DepositPaid DEFAULT (0),
                             BookingStatusId INT               NOT NULL,
                             CreatedAt       DATETIME2(0)      NOT NULL CONSTRAINT DF_Booking_CreatedAt   DEFAULT (SYSUTCDATETIME()),
                             CONSTRAINT PK_Booking               PRIMARY KEY (BookingId),
                             CONSTRAINT FK_Booking_Dress         FOREIGN KEY (DressId)         REFERENCES dbo.Dress(DressId),
                             CONSTRAINT FK_Booking_Customer      FOREIGN KEY (CustomerId)      REFERENCES dbo.Customer(CustomerId),
                             CONSTRAINT FK_Booking_BookingStatus FOREIGN KEY (BookingStatusId) REFERENCES dbo.BookingStatus(BookingStatusId),
                             CONSTRAINT CK_Booking_Dates         CHECK (EndDate > StartDate),
                             CONSTRAINT CK_Booking_Periods       CHECK (NumberOfPeriods >= 1)
);
GO

PRINT 'Tables created.';
GO