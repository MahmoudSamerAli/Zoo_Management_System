package com.zoo.persistence.dataaccess;

import com.zoo.domain.model.Employee;
import com.zoo.domain.model.enums.EmployeeRole;
import com.zoo.persistence.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDataAccess {

    public static List<Employee> loadAll() {
        if (DatabaseManager.getInstance().isSqlAvailable())
            return loadFromSql();
        return loadFromFile();
    }

    public static void saveAll(List<Employee> employees) {
        if (DatabaseManager.getInstance().isSqlAvailable())
            saveToSql(employees);
        saveToFile(employees);
    }

    public static List<Employee> loadFromSql() {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM Employee";
        try (Connection conn = DatabaseManager.getInstance().getSqlStrategy().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Employee(
                        rs.getString("id"), rs.getString("first_name"),
                        rs.getString("last_name"), EmployeeRole.valueOf(rs.getString("role")),
                        rs.getString("department"), rs.getDate("hire_date").toLocalDate(),
                        rs.getDouble("salary"), rs.getString("phone"), rs.getString("email")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return loadFromFile();
        }
        return list;
    }

    public static void saveToSql(List<Employee> employees) {
        try (Connection conn = DatabaseManager.getInstance().getSqlStrategy().getConnection()) {
            saveToSql(employees, conn);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static void saveToSql(List<Employee> employees, Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) { stmt.executeUpdate("DELETE FROM Employee"); }
        String sql = "INSERT INTO Employee (id,first_name,last_name,role,department,hire_date,salary,phone,email) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Employee e : employees) {
                ps.setString(1, e.getId());
                ps.setString(2, e.getFirstName());
                ps.setString(3, e.getLastName());
                ps.setString(4, e.getRole().name());
                ps.setString(5, e.getDepartment());
                ps.setDate(6, Date.valueOf(e.getHireDate()));
                ps.setDouble(7, e.getSalary());
                ps.setString(8, e.getPhoneNumber());
                ps.setString(9, e.getEmail());
                ps.executeUpdate();
            }
        }
    }

    public static List<Employee> loadFromFile() {
        List<String> lines = DatabaseManager.getInstance().getFileStrategy().loadLines("Employee");
        List<Employee> list = new ArrayList<>();
        for (String line : lines) {
            try { list.add(Employee.fromCsv(line)); } catch (Exception ignored) {}
        }
        return list;
    }

    public static void saveToFile(List<Employee> employees) {
        List<String> lines = employees.stream().map(Employee::toCsv).collect(java.util.stream.Collectors.toList());
        DatabaseManager.getInstance().getFileStrategy().saveLines("Employee", lines);
    }
}