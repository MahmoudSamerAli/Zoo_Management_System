package com.zoo.persistence.dataaccess;

import com.zoo.domain.model.Enclosure;
import com.zoo.domain.model.enums.HabitatType;
import com.zoo.persistence.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnclosureDataAccess {

    public static List<Enclosure> loadAll() {
        if (DatabaseManager.getInstance().isSqlAvailable())
            return loadFromSql();
        return loadFromFile();
    }

    public static void saveAll(List<Enclosure> enclosures) {
        if (DatabaseManager.getInstance().isSqlAvailable())
            saveToSql(enclosures);
        saveToFile(enclosures);
    }

    public static List<Enclosure> loadFromSql() {
        List<Enclosure> list = new ArrayList<>();
        String sql = "SELECT * FROM Enclosure";
        try (Connection conn = DatabaseManager.getInstance().getSqlStrategy().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Enclosure(
                        rs.getString("id"), rs.getString("name"),
                        HabitatType.valueOf(rs.getString("habitat_type")),
                        rs.getDouble("area"), rs.getInt("capacity"),
                        rs.getString("location_notes")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return loadFromFile();
        }
        return list;
    }

    public static void saveToSql(List<Enclosure> enclosures) {
        try (Connection conn = DatabaseManager.getInstance().getSqlStrategy().getConnection()) {
            saveToSql(enclosures, conn);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void saveToSql(List<Enclosure> enclosures, Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) { stmt.executeUpdate("DELETE FROM Enclosure"); }
        String sql = "INSERT INTO Enclosure (id,name,habitat_type,area,capacity,location_notes) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Enclosure e : enclosures) {
                ps.setString(1, e.getId());
                ps.setString(2, e.getName());
                ps.setString(3, e.getHabitatType().name());
                ps.setDouble(4, e.getAreaSquareMeters());
                ps.setInt(5, e.getCapacity());
                ps.setString(6, e.getLocationNotes());
                ps.executeUpdate();
            }
        }
    }

    public static List<Enclosure> loadFromFile() {
        List<String> lines = DatabaseManager.getInstance().getFileStrategy().loadLines("Enclosure");
        List<Enclosure> list = new ArrayList<>();
        for (String line : lines) {
            try { list.add(Enclosure.fromCsv(line)); } catch (Exception ignored) {}
        }
        return list;
    }

    public static void saveToFile(List<Enclosure> enclosures) {
        List<String> lines = enclosures.stream().map(Enclosure::toCsv).collect(java.util.stream.Collectors.toList());
        DatabaseManager.getInstance().getFileStrategy().saveLines("Enclosure", lines);
    }
}