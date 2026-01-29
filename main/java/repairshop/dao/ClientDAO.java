package repairshop.dao;

import repairshop.model.Client;
import repairshop.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public List<Client> getAllClients() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients WHERE is_active = TRUE ORDER BY registration_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return clients;
    }

    public Client getClientById(int id) {
        String sql = "SELECT * FROM clients WHERE id = ? AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToClient(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public Client getClientByPhone(String phone) {
        String sql = "SELECT * FROM clients WHERE phone = ? AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, phone);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToClient(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean createClient(Client client) {
        String sql = "INSERT INTO clients (full_name, phone, email, address, " +
                "registration_date, client_type, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, client.getFullName());
            stmt.setString(2, client.getPhone());
            stmt.setString(3, client.getEmail());
            stmt.setString(4, client.getAddress());
            stmt.setDate(5, Date.valueOf(client.getRegistrationDate()));
            stmt.setString(6, client.getClientType());
            stmt.setString(7, client.getNotes());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateClient(Client client) {
        String sql = "UPDATE clients SET full_name = ?, phone = ?, email = ?, " +
                "address = ?, client_type = ?, notes = ?, total_orders = ?, " +
                "total_spent = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, client.getFullName());
            stmt.setString(2, client.getPhone());
            stmt.setString(3, client.getEmail());
            stmt.setString(4, client.getAddress());
            stmt.setString(5, client.getClientType());
            stmt.setString(6, client.getNotes());
            stmt.setInt(7, client.getTotalOrders());
            stmt.setDouble(8, client.getTotalSpent());
            stmt.setInt(9, client.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteClient(int id) {
        String sql = "UPDATE clients SET is_active = FALSE WHERE id = ?";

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

    public List<Client> searchClients(String searchTerm, String clientType) {
        List<Client> clients = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT * FROM clients WHERE is_active = TRUE"
        );

        List<Object> params = new ArrayList<>();

        if (searchTerm != null && !searchTerm.isEmpty()) {
            sql.append(" AND (full_name LIKE ? OR phone LIKE ? OR email LIKE ?)");
            String likeTerm = "%" + searchTerm + "%";
            params.add(likeTerm);
            params.add(likeTerm);
            params.add(likeTerm);
        }

        if (clientType != null && !clientType.equals("Все клиенты")) {
            if (clientType.equals("Постоянные")) {
                sql.append(" AND client_type = 'REGULAR'");
            } else if (clientType.equals("Новые")) {
                sql.append(" AND client_type = 'NEW'");
            } else if (clientType.equals("Юридические лица")) {
                sql.append(" AND client_type = 'CORPORATE'");
            }
        }

        sql.append(" ORDER BY registration_date DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return clients;
    }

    public void updateClientStats(int clientId, double orderAmount) {
        String sql = "UPDATE clients SET total_orders = total_orders + 1, " +
                "total_spent = total_spent + ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, orderAmount);
            stmt.setInt(2, clientId);
            stmt.executeUpdate();

            // Проверяем, нужно ли изменить тип клиента
            updateClientType(clientId);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateClientType(int clientId) {
        String sql = "SELECT total_orders, total_spent FROM clients WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int totalOrders = rs.getInt("total_orders");
                double totalSpent = rs.getDouble("total_spent");

                String newType = "NEW";
                if (totalOrders >= 5 || totalSpent >= 10000) {
                    newType = "REGULAR";
                }

                String updateSql = "UPDATE clients SET client_type = ? WHERE id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setString(1, newType);
                    updateStmt.setInt(2, clientId);
                    updateStmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int getTotalClientCount() {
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

    public int getClientCountByType(String type) {
        String sql = "SELECT COUNT(*) FROM clients WHERE client_type = ? AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, type);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private Client mapResultSetToClient(ResultSet rs) throws SQLException {
        Client client = new Client();
        client.setId(rs.getInt("id"));
        client.setFullName(rs.getString("full_name"));
        client.setPhone(rs.getString("phone"));
        client.setEmail(rs.getString("email"));
        client.setAddress(rs.getString("address"));

        Date regDate = rs.getDate("registration_date");
        if (regDate != null) {
            client.setRegistrationDate(regDate.toLocalDate());
        }

        client.setClientType(rs.getString("client_type"));
        client.setNotes(rs.getString("notes"));
        client.setTotalOrders(rs.getInt("total_orders"));
        client.setTotalSpent(rs.getDouble("total_spent"));
        client.setActive(rs.getBoolean("is_active"));

        return client;
    }
}