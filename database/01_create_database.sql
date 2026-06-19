/* Creates the RentalDress database if it does not already exist. */

IF DB_ID('RentalDress') IS NULL
BEGIN
    CREATE DATABASE RentalDress;
END
GO