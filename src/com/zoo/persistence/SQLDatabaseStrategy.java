package com.zoo.persistence;

import com.zoo.util.Logger;
import java.io.*;
import java.sql.*;
import java.util.Properties;

public class SQLDatabaseStrategy implements DatabaseStrategy {
    private String url, user, password;
    private Connection connection;

    public SQLDatabaseStrategy() {
        Properties props = new Properties();
        try (InputStream is = getClass().getResourceAsStream("/database.properties")) {
            if (is != null) props.load(is);
        } catch (IOException ignored) {}
        if (props.isEmpty()) {
            try (FileInputStream fis = new FileInputStream("database.properties")) {
                props.load(fis);
            } catch (IOException e) { e.printStackTrace(); }
        }
        url = props.getProperty("db.url");
        user = props.getProperty("db.user");
        password = props.getProperty("db.password");
    }

    @Override
    public void connect() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, user, password);
            Logger.getInstance().info("Connected to SQL Server successfully");
            createTablesIfNeeded();
        }
    }

    @Override
    public void disconnect() {
        try { if (connection != null && !connection.isClosed()) connection.close(); } catch (SQLException ignored) {}
    }

    @Override
    public boolean isAvailable() {
        try {
            connect();
            return connection != null && !connection.isClosed();
        } catch (Exception e) { return false; }
    }

    public Connection getConnection() throws SQLException { connect(); return connection; }
    public String getUrl() { return url; }
    public String getUser() { return user; }
    public String getPassword() { return password; }

    private void createTablesIfNeeded() {
        String[] ddl = {
            "IF OBJECT_ID('Species','U') IS NULL CREATE TABLE Species (id VARCHAR(36) PRIMARY KEY, common_name NVARCHAR(100) NOT NULL, scientific_name NVARCHAR(200) NOT NULL, animal_type NVARCHAR(50), native_region NVARCHAR(50), habitat NVARCHAR(50), diet NVARCHAR(50), conservation_status NVARCHAR(50))",
            "IF OBJECT_ID('Animal','U') IS NULL CREATE TABLE Animal (id VARCHAR(36) PRIMARY KEY, name NVARCHAR(100), species_id VARCHAR(36) REFERENCES Species(id), gender NVARCHAR(10), birth_date DATE, enclosure_id VARCHAR(36), weight_kg FLOAT, health_status NVARCHAR(50))",
            "IF OBJECT_ID('Enclosure','U') IS NULL CREATE TABLE Enclosure (id VARCHAR(36) PRIMARY KEY, name NVARCHAR(100), habitat_type NVARCHAR(50), area FLOAT, capacity INT, location_notes NVARCHAR(255))",
            "IF OBJECT_ID('Employee','U') IS NULL CREATE TABLE Employee (id VARCHAR(36) PRIMARY KEY, first_name NVARCHAR(50), last_name NVARCHAR(50), role NVARCHAR(50), department NVARCHAR(100), hire_date DATE, salary DECIMAL(10,2), phone NVARCHAR(20), email NVARCHAR(100))",
            "IF OBJECT_ID('Visitor','U') IS NULL CREATE TABLE Visitor (id VARCHAR(36) PRIMARY KEY, full_name NVARCHAR(100), visit_date DATE, ticket_type NVARCHAR(20), price DECIMAL(6,2))",
            "IF OBJECT_ID('Income','U') IS NULL CREATE TABLE Income (id VARCHAR(36) PRIMARY KEY, transaction_date DATE, type NVARCHAR(50), description NVARCHAR(255), amount DECIMAL(10,2))"
        };
        try (Statement stmt = connection.createStatement()) {
            for (String sql : ddl) stmt.executeUpdate(sql);
            Logger.getInstance().info("Tables verified/created");
        } catch (SQLException e) {
            Logger.getInstance().info("Table creation error: " + e.getMessage());
        }
    }
}