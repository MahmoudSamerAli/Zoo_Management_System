-- =====================================================
-- Complete Zoo Database Setup with User and Password
-- Run this script in SQL Server Management Studio (SSMS)
-- =====================================================

-- 1. Create the database (if it doesn't exist)
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'ZooDB')
BEGIN
    CREATE DATABASE ZooDB;
    PRINT 'Database ZooDB created.';
END
ELSE
    PRINT 'Database ZooDB already exists.';
GO

-- 2. Switch to ZooDB
USE ZooDB;
GO

-- 3. Create a SQL login (server-level) with a password
--    Change the password if desired (keep it consistent with database.properties)
IF NOT EXISTS (SELECT name FROM sys.server_principals WHERE name = 'zoo_user')
BEGIN
    CREATE LOGIN zoo_user WITH PASSWORD = 'zoo123', DEFAULT_DATABASE = ZooDB;
    PRINT 'Login zoo_user created.';
END
ELSE
    PRINT 'Login zoo_user already exists.';
GO

-- 4. Create a database user for that login (if not already mapped)
IF NOT EXISTS (SELECT name FROM sys.database_principals WHERE name = 'zoo_user')
BEGIN
    CREATE USER zoo_user FOR LOGIN zoo_user;
    PRINT 'Database user zoo_user created.';
END
ELSE
    PRINT 'Database user zoo_user already exists.';
GO

-- 5. Grant db_owner role to the user (full permissions)
EXEC sp_addrolemember 'db_owner', 'zoo_user';
PRINT 'Granted db_owner role to zoo_user.';
GO

-- =====================================================
-- 6. Create all tables
-- =====================================================

-- Species table
CREATE TABLE Species (
    id VARCHAR(36) PRIMARY KEY,
    common_name NVARCHAR(100) NOT NULL,
    scientific_name NVARCHAR(200) NOT NULL,
    animal_type NVARCHAR(50),
    native_region NVARCHAR(50),
    habitat NVARCHAR(50),
    diet NVARCHAR(50),
    conservation_status NVARCHAR(50)
);

-- Enclosure table
CREATE TABLE Enclosure (
    id VARCHAR(36) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    habitat_type NVARCHAR(50),
    area FLOAT,
    capacity INT,
    location_notes NVARCHAR(255)
);

-- Animal table
CREATE TABLE Animal (
    id VARCHAR(36) PRIMARY KEY,
    name NVARCHAR(100),
    species_id VARCHAR(36) REFERENCES Species(id) ON DELETE SET NULL,
    gender NVARCHAR(10),
    birth_date DATE,
    enclosure_id VARCHAR(36) REFERENCES Enclosure(id) ON DELETE SET NULL,
    weight_kg FLOAT,
    health_status NVARCHAR(100)
);

-- Employee table
CREATE TABLE Employee (
    id VARCHAR(36) PRIMARY KEY,
    first_name NVARCHAR(50),
    last_name NVARCHAR(50),
    role NVARCHAR(50),
    department NVARCHAR(100),
    hire_date DATE,
    salary DECIMAL(10,2),
    phone NVARCHAR(20),
    email NVARCHAR(100)
);

-- Visitor table
CREATE TABLE Visitor (
    id VARCHAR(36) PRIMARY KEY,
    full_name NVARCHAR(100),
    visit_date DATE,
    ticket_type NVARCHAR(20),
    price DECIMAL(6,2)
);

-- Income table (for additional revenue)
CREATE TABLE Income (
    id VARCHAR(36) PRIMARY KEY,
    transaction_date DATE,
    type NVARCHAR(50),
    description NVARCHAR(255),
    amount DECIMAL(10,2)
);

PRINT 'All tables created.';
GO

-- =====================================================
-- 7. (Optional) Create indexes for performance
-- =====================================================
CREATE INDEX idx_animal_species ON Animal(species_id);
CREATE INDEX idx_animal_enclosure ON Animal(enclosure_id);
CREATE INDEX idx_visitor_date ON Visitor(visit_date);
CREATE INDEX idx_income_date ON Income(transaction_date);
PRINT 'Indexes created.';
GO

-- =====================================================
-- 8. Insert sample data (optional – you can skip or modify)
-- =====================================================

-- Species
INSERT INTO Species (id, common_name, scientific_name, animal_type, native_region, habitat, diet, conservation_status)
VALUES 
('SP001', 'African Lion', 'Panthera leo', 'MAMMAL', 'AFRICA', 'SAVANNAH', 'CARNIVOROUS', 'VULNERABLE'),
('SP002', 'Indian Elephant', 'Elephas maximus', 'MAMMAL', 'ASIA', 'FOREST', 'HERBIVOROUS', 'ENDANGERED'),
('SP003', 'Giraffe', 'Giraffa camelopardalis', 'MAMMAL', 'AFRICA', 'SAVANNAH', 'HERBIVOROUS', 'VULNERABLE'),
('SP004', 'King Penguin', 'Aptenodytes patagonicus', 'BIRD', 'ANTARCTICA', 'POLAR', 'CARNIVOROUS', 'LEAST_CONCERN'),
('SP005', 'Green Anaconda', 'Eunectes murinus', 'REPTILE', 'SOUTH_AMERICA', 'AQUATIC', 'CARNIVOROUS', 'LEAST_CONCERN');

-- Enclosures
INSERT INTO Enclosure (id, name, habitat_type, area, capacity, location_notes)
VALUES 
('ENC01', 'Savannah Plains', 'SAVANNAH', 5000, 30, 'East side near main entrance'),
('ENC02', 'Asian Forest', 'FOREST', 3500, 20, 'North-west corner'),
('ENC03', 'Penguin Cove', 'POLAR', 1200, 15, 'Indoor chilled habitat'),
('ENC04', 'Rainforest Realm', 'RAINFOREST', 2800, 25, 'South building');

-- Animals
INSERT INTO Animal (id, name, species_id, gender, birth_date, enclosure_id, weight_kg, health_status)
VALUES 
('A001', 'Simba', 'SP001', 'MALE', '2018-03-12', 'ENC01', 190.5, 'Healthy'),
('A002', 'Nala', 'SP001', 'FEMALE', '2019-07-05', 'ENC01', 145.2, 'Healthy'),
('A003', 'Raja', 'SP002', 'MALE', '2010-11-20', 'ENC02', 4800.0, 'Excellent'),
('A004', 'Gerald', 'SP003', 'MALE', '2017-05-14', 'ENC01', 1200.0, 'Healthy'),
('A005', 'Pippin', 'SP004', 'MALE', '2020-01-30', 'ENC03', 12.5, 'Vaccinated'),
('A006', 'Luna', 'SP004', 'FEMALE', '2021-02-18', 'ENC03', 11.8, 'Growing well');

-- Employees
INSERT INTO Employee (id, first_name, last_name, role, department, hire_date, salary, phone, email)
VALUES 
('E001', 'John', 'Smith', 'DIRECTOR', 'Management', '2015-06-01', 85000.00, '555-0101', 'john.smith@zoo.com'),
('E002', 'Sarah', 'Jones', 'VETERINARIAN', 'Animal Health', '2018-09-15', 68000.00, '555-0102', 'sarah.jones@zoo.com'),
('E003', 'Mike', 'Brown', 'ZOOKEEPER', 'Savannah', '2020-01-10', 42000.00, '555-0103', 'mike.brown@zoo.com'),
('E004', 'Emma', 'Wilson', 'CURATOR', 'Mammals', '2019-04-22', 62000.00, '555-0104', 'emma.wilson@zoo.com');

-- Visitors
INSERT INTO Visitor (id, full_name, visit_date, ticket_type, price)
VALUES 
('V001', 'Alice Johnson', '2026-04-27', 'ADULT', 20.00),
('V002', 'Bob Miller', '2026-04-27', 'ADULT', 20.00),
('V003', 'Charlie Davis', '2026-04-27', 'CHILD', 0.00),
('V004', 'Diana Prince', '2026-04-26', 'SENIOR', 12.00),
('V005', 'Edward Nygma', '2026-04-26', 'STUDENT', 10.00);

-- Income
INSERT INTO Income (id, transaction_date, type, description, amount)
VALUES 
('I001', '2026-04-27', 'GIFT_SHOP', 'Plush toys sold', 345.50),
('I002', '2026-04-27', 'FOOD_COURT', 'Lunch sales', 678.25),
('I003', '2026-04-27', 'KIOSK', 'Souvenir photos', 120.00),
('I004', '2026-04-26', 'GIFT_SHOP', 'T-shirts and caps', 432.00),
('I005', '2026-04-26', 'DONATION', 'Donation box', 75.50);

PRINT 'Sample data inserted.';
GO

-- Final confirmation
SELECT 'Database ZooDB is ready with tables and sample data.' AS Status;

UPDATE Animal SET health_status = UPPER(health_status);
-- Ensure only valid enum values remain
UPDATE Animal SET health_status = 'HEALTHY' WHERE health_status NOT IN ('HEALTHY','INJURED','SICK','RECOVERING','CRITICAL','VACCINATED');