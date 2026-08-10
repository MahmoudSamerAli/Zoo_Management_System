// ============================================================
// PATTERN: Singleton
// ============================================================
package com.zoo.persistence;

import com.zoo.domain.model.*;
import com.zoo.persistence.dataaccess.*;
import com.zoo.util.DataMerger;
import com.zoo.util.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

public class DatabaseManager {
    private static DatabaseManager instance;
    private SQLDatabaseStrategy sqlStrategy;
    private FileDatabaseStrategy fileStrategy;
    private boolean sqlAvailable;

    private DatabaseManager() {
        sqlStrategy = new SQLDatabaseStrategy();
        fileStrategy = new FileDatabaseStrategy();
        checkAvailability();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    private void checkAvailability() {
        try {
            sqlStrategy.connect();
            sqlAvailable = sqlStrategy.isAvailable();
            if (sqlAvailable) Logger.getInstance().info("SQL database available");
            else Logger.getInstance().info("SQL database unavailable – using file fallback");
        } catch (Exception e) {
            sqlAvailable = false;
            Logger.getInstance().info("SQL connection error: " + e.getMessage());
        }
    }

    public boolean isSqlAvailable() {
        if (sqlAvailable) {
            try {
                if (sqlStrategy.getConnection().isClosed()) checkAvailability();
            } catch (SQLException e) {
                checkAvailability();
            }
        }
        return sqlAvailable;
    }

    public SQLDatabaseStrategy getSqlStrategy() { return sqlStrategy; }
    public FileDatabaseStrategy getFileStrategy() { return fileStrategy; }

    public void syncFileToSql() {
        if (!sqlAvailable) {
            checkAvailability();
            if (!sqlAvailable) throw new RuntimeException("SQL database not available");
        }
        backupFileData();

        Connection conn = null;
        try {
            // Load from file
            List<Animal> fileAnimals = AnimalDataAccess.loadFromFile();
            List<Enclosure> fileEnclosures = EnclosureDataAccess.loadFromFile();
            List<Employee> fileEmployees = EmployeeDataAccess.loadFromFile();
            List<Species> fileSpecies = SpeciesDataAccess.loadFromFile();
            List<Visitor> fileVisitors = VisitorDataAccess.loadFromFile();
            List<Income> fileIncomes = IncomeDataAccess.loadFromFile();

            // Load from SQL
            List<Animal> sqlAnimals = AnimalDataAccess.loadFromSql();
            List<Enclosure> sqlEnclosures = EnclosureDataAccess.loadFromSql();
            List<Employee> sqlEmployees = EmployeeDataAccess.loadFromSql();
            List<Species> sqlSpecies = SpeciesDataAccess.loadFromSql();
            List<Visitor> sqlVisitors = VisitorDataAccess.loadFromSql();
            List<Income> sqlIncomes = IncomeDataAccess.loadFromSql();

            // Merge
            List<Animal> mergedAnimals = DataMerger.merge(sqlAnimals, fileAnimals, Animal::getId);
            List<Enclosure> mergedEnclosures = DataMerger.merge(sqlEnclosures, fileEnclosures, Enclosure::getId);
            List<Employee> mergedEmployees = DataMerger.merge(sqlEmployees, fileEmployees, Employee::getId);
            List<Species> mergedSpecies = DataMerger.merge(sqlSpecies, fileSpecies, Species::getId);
            List<Visitor> mergedVisitors = DataMerger.merge(sqlVisitors, fileVisitors, Visitor::getId);
            List<Income> mergedIncomes = DataMerger.merge(sqlIncomes, fileIncomes, Income::getId);

            conn = DriverManager.getConnection(sqlStrategy.getUrl(), sqlStrategy.getUser(), sqlStrategy.getPassword());
            conn.setAutoCommit(false);

            SpeciesDataAccess.saveToSql(mergedSpecies, conn);
            AnimalDataAccess.saveToSql(mergedAnimals, conn);
            EnclosureDataAccess.saveToSql(mergedEnclosures, conn);
            EmployeeDataAccess.saveToSql(mergedEmployees, conn);
            VisitorDataAccess.saveToSql(mergedVisitors, conn);
            IncomeDataAccess.saveToSql(mergedIncomes, conn);

            conn.commit();

            SpeciesDataAccess.saveToFile(mergedSpecies);
            AnimalDataAccess.saveToFile(mergedAnimals);
            EnclosureDataAccess.saveToFile(mergedEnclosures);
            EmployeeDataAccess.saveToFile(mergedEmployees);       
            VisitorDataAccess.saveToFile(mergedVisitors);
            IncomeDataAccess.saveToFile(mergedIncomes);

            Logger.getInstance().info("Bidirectional sync completed.");
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) {}
            Logger.getInstance().info("Sync failed: " + e.getMessage());
            throw new RuntimeException("Sync failed", e);
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException e) {}
        }
    }

    private void backupFileData() {
        try {
            java.nio.file.Path src = java.nio.file.Paths.get(System.getProperty("user.dir"), "zoo_fallback_data");
            if (!java.nio.file.Files.exists(src)) return;
            java.nio.file.Path backup = java.nio.file.Paths.get(System.getProperty("user.dir"), "zoo_backup");
            if (java.nio.file.Files.exists(backup)) {
                java.nio.file.Files.walk(backup)
                    .sorted(java.util.Comparator.reverseOrder())
                    .map(java.nio.file.Path::toFile)
                    .forEach(java.io.File::delete);
            }
            java.nio.file.Files.walk(src).forEach(source -> {
                try {
                    java.nio.file.Path dest = backup.resolve(src.relativize(source));
                    if (java.nio.file.Files.isDirectory(source)) java.nio.file.Files.createDirectories(dest);
                    else java.nio.file.Files.copy(source, dest, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                } catch (Exception ignored) {}
            });
            Logger.getInstance().info("Backup created at " + backup);
        } catch (Exception e) {
            Logger.getInstance().info("Backup failed: " + e.getMessage());
        }
    }
}