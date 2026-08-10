package com.zoo.persistence.dataaccess;

import com.zoo.domain.model.Visitor;
import com.zoo.domain.model.enums.TicketType;
import com.zoo.persistence.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VisitorDataAccess {

    public static List<Visitor> loadAll() {
        if (DatabaseManager.getInstance().isSqlAvailable())
            return loadFromSql();
        return loadFromFile();
    }

    public static void saveAll(List<Visitor> visitors) {
        if (DatabaseManager.getInstance().isSqlAvailable())
            saveToSql(visitors);
        saveToFile(visitors);
    }

    public static List<Visitor> loadFromSql() {
        List<Visitor> list = new ArrayList<>();
        String sql = "SELECT * FROM Visitor";
        try (Connection conn = DatabaseManager.getInstance().getSqlStrategy().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Visitor v = new Visitor(
                        rs.getString("id"),
                        rs.getString("full_name"),
                        TicketType.valueOf(rs.getString("ticket_type")),
                        rs.getDate("visit_date").toLocalDate());
                try {
                    java.lang.reflect.Field f = Visitor.class.getDeclaredField("ticketPrice");
                    f.setAccessible(true);
                    f.set(v, rs.getDouble("price"));
                } catch (Exception ignored) {}
                list.add(v);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return loadFromFile();
        }
        return list;
    }

    public static void saveToSql(List<Visitor> visitors) {
        try (Connection conn = DatabaseManager.getInstance().getSqlStrategy().getConnection()) {
            saveToSql(visitors, conn);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void saveToSql(List<Visitor> visitors, Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) { stmt.executeUpdate("DELETE FROM Visitor"); }
        String sql = "INSERT INTO Visitor (id,full_name,visit_date,ticket_type,price) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Visitor v : visitors) {
                ps.setString(1, v.getId());
                ps.setString(2, v.getFullName());
                ps.setDate(3, Date.valueOf(v.getVisitDate()));
                ps.setString(4, v.getTicketType().name());
                ps.setDouble(5, v.getTicketPrice());
                ps.executeUpdate();
            }
        }
    }

    public static List<Visitor> loadFromFile() {
        List<String> lines = DatabaseManager.getInstance().getFileStrategy().loadLines("Visitor");
        List<Visitor> list = new ArrayList<>();
        for (String line : lines) {
            try { list.add(Visitor.fromCsv(line)); } catch (Exception ignored) {}
        }
        return list;
    }

    public static void saveToFile(List<Visitor> visitors) {
        List<String> lines = visitors.stream().map(Visitor::toCsv).collect(java.util.stream.Collectors.toList());
        DatabaseManager.getInstance().getFileStrategy().saveLines("Visitor", lines);
    }
}