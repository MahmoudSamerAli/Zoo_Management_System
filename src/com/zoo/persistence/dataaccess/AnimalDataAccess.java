package com.zoo.persistence.dataaccess;

import com.zoo.domain.model.Animal;
import com.zoo.domain.model.Species;
import com.zoo.domain.model.enums.Gender;
import com.zoo.domain.model.enums.HealthStatus;
import com.zoo.persistence.DatabaseManager;

import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class AnimalDataAccess {

    public static List<Animal> loadAll() {
        if (DatabaseManager.getInstance().isSqlAvailable())
            return loadFromSql();
        return loadFromFile();
    }

    public static void saveAll(List<Animal> animals) {
        if (DatabaseManager.getInstance().isSqlAvailable())
            saveToSql(animals);
        saveToFile(animals);
    }

    public static List<Animal> loadFromSql() {
        Map<String, Species> speciesMap = SpeciesDataAccess.loadAll().stream()
                .collect(Collectors.toMap(Species::getId, s -> s));
        List<Animal> list = new ArrayList<>();
        String sql = "SELECT * FROM Animal";
        try (Connection conn = DatabaseManager.getInstance().getSqlStrategy().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String healthStr = rs.getString("health_status");
                HealthStatus health;
                try { health = HealthStatus.valueOf(healthStr.toUpperCase()); }
                catch (IllegalArgumentException e) { health = HealthStatus.HEALTHY; }
                list.add(new Animal(
                        rs.getString("id"), rs.getString("name"),
                        speciesMap.get(rs.getString("species_id")),
                        Gender.valueOf(rs.getString("gender")),
                        rs.getDate("birth_date").toLocalDate(),
                        rs.getString("enclosure_id"),
                        rs.getDouble("weight_kg"), health));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return loadFromFile();
        }
        return list;
    }

    public static void saveToSql(List<Animal> animals) {
        try (Connection conn = DatabaseManager.getInstance().getSqlStrategy().getConnection()) {
            saveToSql(animals, conn);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void saveToSql(List<Animal> animals, Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) { stmt.executeUpdate("DELETE FROM Animal"); }
        String sql = "INSERT INTO Animal (id,name,species_id,gender,birth_date,enclosure_id,weight_kg,health_status) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Animal a : animals) {
                ps.setString(1, a.getId());
                ps.setString(2, a.getName());
                ps.setString(3, a.getSpecies().getId());
                ps.setString(4, a.getGender().name());
                ps.setDate(5, Date.valueOf(a.getBirthDate()));
                ps.setString(6, a.getEnclosureId());
                ps.setDouble(7, a.getWeightKg());
                ps.setString(8, a.getHealthStatus().name());
                ps.executeUpdate();
            }
        }
    }

    public static List<Animal> loadFromFile() {
        Map<String, Species> speciesMap = SpeciesDataAccess.loadAll().stream()
                .collect(Collectors.toMap(Species::getId, s -> s));
        List<String> lines = DatabaseManager.getInstance().getFileStrategy().loadLines("Animal");
        List<Animal> list = new ArrayList<>();
        for (String line : lines) {
            try { list.add(Animal.fromCsv(line, speciesMap)); } catch (Exception ignored) {}
        }
        return list;
    }

    public static void saveToFile(List<Animal> animals) {
        List<String> lines = animals.stream().map(Animal::toCsv).collect(Collectors.toList());
        DatabaseManager.getInstance().getFileStrategy().saveLines("Animal", lines);
    }
}