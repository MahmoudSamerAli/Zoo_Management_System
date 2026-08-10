package com.zoo.persistence.dataaccess;

import com.zoo.domain.model.Species;
import com.zoo.domain.model.enums.*;
import com.zoo.persistence.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SpeciesDataAccess {

    public static List<Species> loadAll() {
        if (DatabaseManager.getInstance().isSqlAvailable())
            return loadFromSql();
        return loadFromFile();
    }

    public static void saveAll(List<Species> speciesList) {
        if (DatabaseManager.getInstance().isSqlAvailable())
            saveToSql(speciesList);
        saveToFile(speciesList);
    }

    public static List<Species> loadFromSql() {
        List<Species> list = new ArrayList<>();
        String sql = "SELECT * FROM Species";
        try (Connection conn = DatabaseManager.getInstance().getSqlStrategy().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Species(
                        rs.getString("id"),
                        rs.getString("common_name"),
                        rs.getString("scientific_name"),
                        AnimalType.valueOf(rs.getString("animal_type")),
                        Region.valueOf(rs.getString("native_region")),
                        HabitatType.valueOf(rs.getString("habitat")),
                        Diet.valueOf(rs.getString("diet")),
                        ConservationStatus.valueOf(rs.getString("conservation_status"))));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return loadFromFile();
        }
        return list;
    }

    public static void saveToSql(List<Species> speciesList) {
        try (Connection conn = DatabaseManager.getInstance().getSqlStrategy().getConnection()) {
            saveToSql(speciesList, conn);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void saveToSql(List<Species> speciesList, Connection conn) throws SQLException {
        // Do NOT delete all species. Instead, insert only those that don't exist.
        String checkSql = "SELECT COUNT(*) FROM Species WHERE id = ?";
        String insertSql = "INSERT INTO Species (id,common_name,scientific_name,animal_type,native_region,habitat,diet,conservation_status) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
            for (Species s : speciesList) {
                checkStmt.setString(1, s.getId());
                ResultSet rs = checkStmt.executeQuery();
                rs.next();
                if (rs.getInt(1) == 0) {
                    insertStmt.setString(1, s.getId());
                    insertStmt.setString(2, s.getCommonName());
                    insertStmt.setString(3, s.getScientificName());
                    insertStmt.setString(4, s.getAnimalType().name());
                    insertStmt.setString(5, s.getNativeRegion().name());
                    insertStmt.setString(6, s.getPreferredHabitat().name());
                    insertStmt.setString(7, s.getDiet().name());
                    insertStmt.setString(8, s.getConservationStatus().name());
                    insertStmt.executeUpdate();
                }
                rs.close();
            }
        }
    }

    public static List<Species> loadFromFile() {
        List<String> lines = DatabaseManager.getInstance().getFileStrategy().loadLines("Species");
        List<Species> list = new ArrayList<>();
        for (String line : lines) {
            try { list.add(Species.fromCsv(line)); } catch (Exception ignored) {}
        }
        return list;
    }

    public static void saveToFile(List<Species> speciesList) {
        List<String> lines = speciesList.stream().map(Species::toCsv).collect(java.util.stream.Collectors.toList());
        DatabaseManager.getInstance().getFileStrategy().saveLines("Species", lines);
    }
}