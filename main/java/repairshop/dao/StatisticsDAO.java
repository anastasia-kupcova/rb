package repairshop.dao;

import repairshop.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class StatisticsDAO {

    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // Общее количество заказов
        stats.put("totalOrders", getTotalOrders());

        // Заказы в работе
        stats.put("inProgressOrders", getOrdersCountByStatus("IN_PROGRESS"));

        // Заказы, ожидающие запчастей
        stats.put("waitingPartsOrders", getOrdersCountByStatus("WAITING_PARTS"));

        // Общая выручка за текущий месяц
        LocalDate now = LocalDate.now();
        stats.put("monthlyRevenue", getMonthlyRevenue(now.getYear(), now.getMonthValue()));

        // Количество клиентов
        stats.put("totalClients", getTotalClients());

        // Количество запчастей
        stats.put("totalParts", getTotalParts());

        // Количество сотрудников
        stats.put("totalEmployees", getTotalEmployees());

        // Средний чек
        stats.put("averageOrderValue", getAverageOrderValue());

        // Прибыль за месяц
        stats.put("monthlyProfit", getMonthlyProfit(now.getYear(), now.getMonthValue()));

        return stats;
    }

    private int getTotalOrders() {
        String sql = "SELECT COUNT(*) FROM repair_orders";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private int getOrdersCountByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM repair_orders WHERE status = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private double getMonthlyRevenue(int year, int month) {
        String sql = "SELECT SUM(total_cost) FROM repair_orders " +
                "WHERE YEAR(actual_completion_date) = ? " +
                "AND MONTH(actual_completion_date) = ? " +
                "AND status = 'COMPLETED'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, year);
            stmt.setInt(2, month);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private int getTotalClients() {
        String sql = "SELECT COUNT(*) FROM clients WHERE is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private int getTotalParts() {
        String sql = "SELECT COUNT(*) FROM spare_parts WHERE is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private int getTotalEmployees() {
        String sql = "SELECT COUNT(*) FROM users WHERE role IN ('TECHNICIAN', 'MANAGER', 'ADMIN') " +
                "AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private double getAverageOrderValue() {
        String sql = "SELECT AVG(total_cost) FROM repair_orders WHERE status = 'COMPLETED'";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private double getMonthlyProfit(int year, int month) {
        // Упрощенный расчет прибыли: выручка - затраты на запчасти
        double revenue = getMonthlyRevenue(year, month);

        // Затраты на запчасти за месяц
        String sql = "SELECT SUM(op.quantity * sp.purchase_price) " +
                "FROM order_parts op " +
                "JOIN repair_orders ro ON op.order_id = ro.id " +
                "JOIN spare_parts sp ON op.part_id = sp.id " +
                "WHERE YEAR(ro.actual_completion_date) = ? " +
                "AND MONTH(ro.actual_completion_date) = ? " +
                "AND ro.status = 'COMPLETED'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, year);
            stmt.setInt(2, month);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                double partsCost = rs.getDouble(1);
                return revenue - partsCost;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return revenue;
    }

    public Map<String, Integer> getOrdersByStatus() {
        Map<String, Integer> statusCount = new HashMap<>();
        String sql = "SELECT status, COUNT(*) as count FROM repair_orders GROUP BY status";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                statusCount.put(rs.getString("status"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return statusCount;
    }

    public Map<String, Integer> getOrdersByDeviceType() {
        Map<String, Integer> deviceCount = new HashMap<>();
        String sql = "SELECT d.device_type, COUNT(*) as count " +
                "FROM repair_orders ro " +
                "JOIN devices d ON ro.device_id = d.id " +
                "GROUP BY d.device_type";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                deviceCount.put(rs.getString("device_type"), rs.getInt("count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return deviceCount;
    }

    public Map<String, Double> getMonthlyRevenueTrend(int year) {
        Map<String, Double> monthlyRevenue = new HashMap<>();

        for (int month = 1; month <= 12; month++) {
            double revenue = getMonthlyRevenue(year, month);
            monthlyRevenue.put(String.format("%02d", month), revenue);
        }

        return monthlyRevenue;
    }

    public Map<String, Integer> getTopTechnicians(int limit) {
        Map<String, Integer> technicianStats = new HashMap<>();
        String sql = "SELECT u.full_name, COUNT(ro.id) as order_count " +
                "FROM repair_orders ro " +
                "JOIN users u ON ro.technician_id = u.id " +
                "WHERE ro.status = 'COMPLETED' " +
                "GROUP BY u.full_name " +
                "ORDER BY order_count DESC " +
                "LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                technicianStats.put(rs.getString("full_name"), rs.getInt("order_count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return technicianStats;
    }

    public Map<String, Integer> getPopularParts(int limit) {
        Map<String, Integer> partStats = new HashMap<>();
        String sql = "SELECT sp.name, SUM(op.quantity) as total_used " +
                "FROM order_parts op " +
                "JOIN spare_parts sp ON op.part_id = sp.id " +
                "GROUP BY sp.name " +
                "ORDER BY total_used DESC " +
                "LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                partStats.put(rs.getString("name"), rs.getInt("total_used"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return partStats;
    }
}