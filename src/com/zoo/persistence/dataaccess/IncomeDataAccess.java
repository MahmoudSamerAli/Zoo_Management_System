package com.zoo.persistence.dataaccess;

import com.zoo.domain.model.Income;
import com.zoo.domain.model.enums.IncomeType;
import com.zoo.persistence.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IncomeDataAccess {

    public static List<Income> loadAll() {
        if (DatabaseManager.getInstance().isSqlAvailable())
            return loadFromSql();
        return loadFromFile();
    }

    public static void saveAll(List<Income> incomes) {
        if (DatabaseManager.getInstance().isSqlAvailable())
            saveToSql(incomes);
        saveToFile(incomes);
    }

    public static List<Income> loadFromSql() {
        List<Income> list = new ArrayList<>();
        String sql = "SELECT * FROM Income";
        try (Connection conn = DatabaseManager.getInstance().getSqlStrategy().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Income(
                        rs.getString("id"),
                        rs.getDate("transaction_date").toLocalDate(),
                        IncomeType.valueOf(rs.getString("type")),
                        rs.getString("description"),
                        rs.getDouble("amount")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return loadFromFile();
        }
        return list;
    }

    public static void saveToSql(List<Income> incomes) {
        try (Connection conn = DatabaseManager.getInstance().getSqlStrategy().getConnection()) {
            saveToSql(incomes, conn);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void saveToSql(List<Income> incomes, Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) { stmt.executeUpdate("DELETE FROM Income"); }
        String sql = "INSERT INTO Income (id,transaction_date,type,description,amount) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Income i : incomes) {
                ps.setString(1, i.getId());
                ps.setDate(2, Date.valueOf(i.getDate()));
                ps.setString(3, i.getType().name());
                ps.setString(4, i.getDescription());
                ps.setDouble(5, i.getAmount());
                ps.executeUpdate();
            }
        }
    }

    public static List<Income> loadFromFile() {
        List<String> lines = DatabaseManager.getInstance().getFileStrategy().loadLines("Income");
        List<Income> list = new ArrayList<>();
        for (String line : lines) {
            try { list.add(Income.fromCsv(line)); } catch (Exception ignored) {}
        }
        return list;
    }

    public static void saveToFile(List<Income> incomes) {
        List<String> lines = incomes.stream().map(Income::toCsv).collect(java.util.stream.Collectors.toList());
        DatabaseManager.getInstance().getFileStrategy().saveLines("Income", lines);
    }
}