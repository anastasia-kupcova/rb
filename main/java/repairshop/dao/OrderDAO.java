package repairshop.dao;

import repairshop.model.Order;
import repairshop.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT r.*, c.full_name as client_name, d.brand || ' ' || d.model as device_info " +
                "FROM repair_orders r " +
                "LEFT JOIN clients c ON r.client_id = c.id " +
                "LEFT JOIN devices d ON r.device_id = d.id " +
                "ORDER BY r.acceptance_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    public Order getOrderById(int id) {
        String sql = "SELECT r.*, c.full_name as client_name, d.brand || ' ' || d.model as device_info " +
                "FROM repair_orders r " +
                "LEFT JOIN clients c ON r.client_id = c.id " +
                "LEFT JOIN devices d ON r.device_id = d.id " +
                "WHERE r.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToOrder(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean createOrder(Order order) {
        String sql = "INSERT INTO repair_orders (order_number, client_id, device_id, " +
                "technician_id, receptionist_id, problem_description, acceptance_date, " +
                "estimated_completion_date, status, total_cost) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, order.getOrderNumber());
            stmt.setInt(2, order.getClientId());
            stmt.setInt(3, order.getDeviceId());
            stmt.setInt(4, order.getTechnicianId());
            stmt.setInt(5, order.getReceptionistId());
            stmt.setString(6, order.getProblemDescription());
            stmt.setDate(7, Date.valueOf(order.getAcceptanceDate()));
            stmt.setDate(8, order.getEstimatedCompletionDate() != null ?
                    Date.valueOf(order.getEstimatedCompletionDate()) : null);
            stmt.setString(9, order.getStatus());
            stmt.setDouble(10, order.getTotalCost());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateOrder(Order order) {
        String sql = "UPDATE repair_orders SET " +
                "technician_id = ?, diagnosis = ?, status = ?, " +
                "total_cost = ?, paid_amount = ?, payment_status = ?, " +
                "actual_completion_date = ?, notes = ? " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, order.getTechnicianId());
            stmt.setString(2, order.getDiagnosis());
            stmt.setString(3, order.getStatus());
            stmt.setDouble(4, order.getTotalCost());
            stmt.setDouble(5, order.getPaidAmount());
            stmt.setString(6, order.getPaymentStatus());
            stmt.setDate(7, order.getActualCompletionDate() != null ?
                    Date.valueOf(order.getActualCompletionDate()) : null);
            stmt.setString(8, order.getNotes());
            stmt.setInt(9, order.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteOrder(int id) {
        String sql = "DELETE FROM repair_orders WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Order> searchOrders(String searchTerm, String status,
                                    LocalDate dateFrom, LocalDate dateTo) {
        List<Order> orders = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT r.*, c.full_name as client_name, d.brand || ' ' || d.model as device_info " +
                        "FROM repair_orders r " +
                        "LEFT JOIN clients c ON r.client_id = c.id " +
                        "LEFT JOIN devices d ON r.device_id = d.id " +
                        "WHERE 1=1"
        );

        List<Object> params = new ArrayList<>();

        if (searchTerm != null && !searchTerm.isEmpty()) {
            sql.append(" AND (r.order_number LIKE ? OR c.full_name LIKE ? OR d.brand LIKE ? OR d.model LIKE ?)");
            String likeTerm = "%" + searchTerm + "%";
            params.add(likeTerm);
            params.add(likeTerm);
            params.add(likeTerm);
            params.add(likeTerm);
        }

        if (status != null && !status.equals("Все")) {
            sql.append(" AND r.status = ?");
            params.add(status);
        }

        if (dateFrom != null) {
            sql.append(" AND r.acceptance_date >= ?");
            params.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" AND r.acceptance_date <= ?");
            params.add(Date.valueOf(dateTo));
        }

        sql.append(" ORDER BY r.acceptance_date DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    public int getOrderCountByStatus(String status) {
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

    public double getMonthlyRevenue(int year, int month) {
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

    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setOrderNumber(rs.getString("order_number"));
        order.setClientId(rs.getInt("client_id"));
        order.setDeviceId(rs.getInt("device_id"));
        order.setTechnicianId(rs.getInt("technician_id"));
        order.setReceptionistId(rs.getInt("receptionist_id"));
        order.setProblemDescription(rs.getString("problem_description"));
        order.setDiagnosis(rs.getString("diagnosis"));

        Date acceptanceDate = rs.getDate("acceptance_date");
        if (acceptanceDate != null) {
            order.setAcceptanceDate(acceptanceDate.toLocalDate());
        }

        Date estimatedDate = rs.getDate("estimated_completion_date");
        if (estimatedDate != null) {
            order.setEstimatedCompletionDate(estimatedDate.toLocalDate());
        }

        Date actualDate = rs.getDate("actual_completion_date");
        if (actualDate != null) {
            order.setActualCompletionDate(actualDate.toLocalDate());
        }

        order.setStatus(rs.getString("status"));
        order.setTotalCost(rs.getDouble("total_cost"));
        order.setPaidAmount(rs.getDouble("paid_amount"));
        order.setPaymentStatus(rs.getString("payment_status"));
        order.setNotes(rs.getString("notes"));

        // Дополнительные поля
        order.setClientName(rs.getString("client_name"));
        order.setDeviceInfo(rs.getString("device_info"));

        return order;
    }

    public String generateOrderNumber() {
        String sql = "SELECT MAX(id) FROM repair_orders";
        String prefix = "ORD-";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int maxId = 0;
            if (rs.next()) {
                maxId = rs.getInt(1);
            }

            int nextId = maxId + 1;
            LocalDate now = LocalDate.now();
            int year = now.getYear();
            int month = now.getMonthValue();

            return String.format("%s%04d-%02d%04d", prefix, year, month, nextId);

        } catch (SQLException e) {
            e.printStackTrace();
            return prefix + "0000-000000";
        }
    }
}