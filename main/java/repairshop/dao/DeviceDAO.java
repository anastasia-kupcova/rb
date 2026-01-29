package repairshop.dao;

import repairshop.model.Device;
import repairshop.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DeviceDAO {

    public List<Device> getAllDevices() {
        List<Device> devices = new ArrayList<>();
        String sql = "SELECT d.*, c.full_name as client_name FROM devices d " +
                "LEFT JOIN clients c ON d.client_id = c.id ORDER BY d.brand, d.model";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                devices.add(mapResultSetToDevice(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return devices;
    }

    public Device getDeviceById(int id) {
        String sql = "SELECT d.*, c.full_name as client_name FROM devices d " +
                "LEFT JOIN clients c ON d.client_id = c.id WHERE d.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToDevice(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Device> getDevicesByClient(int clientId) {
        List<Device> devices = new ArrayList<>();
        String sql = "SELECT d.*, c.full_name as client_name FROM devices d " +
                "LEFT JOIN clients c ON d.client_id = c.id " +
                "WHERE d.client_id = ? ORDER BY d.brand, d.model";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                devices.add(mapResultSetToDevice(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return devices;
    }

    public boolean createDevice(Device device) {
        String sql = "INSERT INTO devices (brand, model, device_type, serial_number, " +
                "specifications, purchase_date, warranty_until, client_id, condition, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, device.getBrand());
            stmt.setString(2, device.getModel());
            stmt.setString(3, device.getDeviceType());
            stmt.setString(4, device.getSerialNumber());
            stmt.setString(5, device.getSpecifications());
            stmt.setDate(6, device.getPurchaseDate() != null ?
                    Date.valueOf(device.getPurchaseDate()) : null);
            stmt.setDate(7, device.getWarrantyUntil() != null ?
                    Date.valueOf(device.getWarrantyUntil()) : null);
            stmt.setInt(8, device.getClientId());
            stmt.setString(9, device.getCondition());
            stmt.setString(10, device.getNotes());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        device.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateDevice(Device device) {
        String sql = "UPDATE devices SET brand = ?, model = ?, device_type = ?, " +
                "serial_number = ?, specifications = ?, purchase_date = ?, " +
                "warranty_until = ?, client_id = ?, condition = ?, notes = ? " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, device.getBrand());
            stmt.setString(2, device.getModel());
            stmt.setString(3, device.getDeviceType());
            stmt.setString(4, device.getSerialNumber());
            stmt.setString(5, device.getSpecifications());
            stmt.setDate(6, device.getPurchaseDate() != null ?
                    Date.valueOf(device.getPurchaseDate()) : null);
            stmt.setDate(7, device.getWarrantyUntil() != null ?
                    Date.valueOf(device.getWarrantyUntil()) : null);
            stmt.setInt(8, device.getClientId());
            stmt.setString(9, device.getCondition());
            stmt.setString(10, device.getNotes());
            stmt.setInt(11, device.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteDevice(int id) {
        String sql = "DELETE FROM devices WHERE id = ?";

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

    public List<Device> searchDevices(String searchTerm, String deviceType) {
        List<Device> devices = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT d.*, c.full_name as client_name FROM devices d " +
                        "LEFT JOIN clients c ON d.client_id = c.id WHERE 1=1"
        );

        List<Object> params = new ArrayList<>();

        if (searchTerm != null && !searchTerm.isEmpty()) {
            sql.append(" AND (d.brand LIKE ? OR d.model LIKE ? OR d.serial_number LIKE ? OR c.full_name LIKE ?)");
            String likeTerm = "%" + searchTerm + "%";
            params.add(likeTerm);
            params.add(likeTerm);
            params.add(likeTerm);
            params.add(likeTerm);
        }

        if (deviceType != null && !deviceType.equals("Все")) {
            sql.append(" AND d.device_type = ?");
            params.add(deviceType);
        }

        sql.append(" ORDER BY d.brand, d.model");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                devices.add(mapResultSetToDevice(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return devices;
    }

    public int getDeviceCount() {
        String sql = "SELECT COUNT(*) FROM devices";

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

    public List<String> getAllDeviceTypes() {
        List<String> types = new ArrayList<>();
        String sql = "SELECT DISTINCT device_type FROM devices ORDER BY device_type";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                types.add(rs.getString("device_type"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return types;
    }

    public List<String> getAllConditions() {
        List<String> conditions = new ArrayList<>();
        String sql = "SELECT DISTINCT condition FROM devices ORDER BY condition";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                conditions.add(rs.getString("condition"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return conditions;
    }

    private Device mapResultSetToDevice(ResultSet rs) throws SQLException {
        Device device = new Device();
        device.setId(rs.getInt("id"));
        device.setBrand(rs.getString("brand"));
        device.setModel(rs.getString("model"));
        device.setDeviceType(rs.getString("device_type"));
        device.setSerialNumber(rs.getString("serial_number"));
        device.setSpecifications(rs.getString("specifications"));

        Date purchaseDate = rs.getDate("purchase_date");
        if (purchaseDate != null) {
            device.setPurchaseDate(purchaseDate.toLocalDate());
        }

        Date warrantyDate = rs.getDate("warranty_until");
        if (warrantyDate != null) {
            device.setWarrantyUntil(warrantyDate.toLocalDate());
        }

        device.setClientId(rs.getInt("client_id"));
        device.setCondition(rs.getString("condition"));
        device.setNotes(rs.getString("notes"));

        // Дополнительное поле
        device.setClientName(rs.getString("client_name"));

        return device;
    }

    public boolean deviceExists(String serialNumber) {
        String sql = "SELECT COUNT(*) FROM devices WHERE serial_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, serialNumber);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}