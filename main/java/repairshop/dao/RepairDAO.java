package repairshop.dao;

import repairshop.model.Repair;
import repairshop.model.SparePart;
import repairshop.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RepairDAO {

    public List<Repair> getAllRepairs() {
        List<Repair> repairs = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name as technician_name, " +
                "ro.order_number, d.brand || ' ' || d.model as device_info " +
                "FROM work_logs r " +
                "LEFT JOIN users u ON r.technician_id = u.id " +
                "LEFT JOIN repair_orders ro ON r.order_id = ro.id " +
                "LEFT JOIN devices d ON ro.device_id = d.id " +
                "ORDER BY r.start_time DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                repairs.add(mapResultSetToRepair(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении списка ремонтов: " + e.getMessage());
            e.printStackTrace();
        }

        return repairs;
    }

    public Repair getRepairById(int id) {
        String sql = "SELECT r.*, u.full_name as technician_name, " +
                "ro.order_number, d.brand || ' ' || d.model as device_info " +
                "FROM work_logs r " +
                "LEFT JOIN users u ON r.technician_id = u.id " +
                "LEFT JOIN repair_orders ro ON r.order_id = ro.id " +
                "LEFT JOIN devices d ON ro.device_id = d.id " +
                "WHERE r.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Repair repair = mapResultSetToRepair(rs);
                // Загружаем использованные запчасти
                repair.setUsedParts(getUsedPartsForRepair(id));
                return repair;
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении ремонта по ID: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public List<Repair> getRepairsByOrder(int orderId) {
        List<Repair> repairs = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name as technician_name, " +
                "ro.order_number, d.brand || ' ' || d.model as device_info " +
                "FROM work_logs r " +
                "LEFT JOIN users u ON r.technician_id = u.id " +
                "LEFT JOIN repair_orders ro ON r.order_id = ro.id " +
                "LEFT JOIN devices d ON ro.device_id = d.id " +
                "WHERE r.order_id = ? " +
                "ORDER BY r.start_time DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Repair repair = mapResultSetToRepair(rs);
                repair.setUsedParts(getUsedPartsForRepair(repair.getId()));
                repairs.add(repair);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении ремонтов по заказу: " + e.getMessage());
            e.printStackTrace();
        }

        return repairs;
    }

    public List<Repair> getRepairsByTechnician(int technicianId, LocalDate dateFrom, LocalDate dateTo) {
        List<Repair> repairs = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT r.*, u.full_name as technician_name, " +
                        "ro.order_number, d.brand || ' ' || d.model as device_info " +
                        "FROM work_logs r " +
                        "LEFT JOIN users u ON r.technician_id = u.id " +
                        "LEFT JOIN repair_orders ro ON r.order_id = ro.id " +
                        "LEFT JOIN devices d ON ro.device_id = d.id " +
                        "WHERE r.technician_id = ?"
        );

        List<Object> params = new ArrayList<>();
        params.add(technicianId);

        if (dateFrom != null) {
            sql.append(" AND DATE(r.start_time) >= ?");
            params.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" AND DATE(r.start_time) <= ?");
            params.add(Date.valueOf(dateTo));
        }

        sql.append(" ORDER BY r.start_time DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                repairs.add(mapResultSetToRepair(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении ремонтов техника: " + e.getMessage());
            e.printStackTrace();
        }

        return repairs;
    }

    public boolean createRepair(Repair repair) {
        String sql = "INSERT INTO work_logs (technician_id, order_id, start_time, " +
                "end_time, work_description, hours_spent) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Начинаем транзакцию

            // Сохраняем ремонт
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                stmt.setInt(1, repair.getTechnicianId());
                stmt.setInt(2, repair.getOrderId());
                stmt.setTimestamp(3, repair.getStartTime() != null ?
                        Timestamp.valueOf(repair.getStartTime()) :
                        Timestamp.valueOf(LocalDateTime.now()));
                stmt.setTimestamp(4, repair.getEndTime() != null ?
                        Timestamp.valueOf(repair.getEndTime()) : null);
                stmt.setString(5, repair.getDescription());
                stmt.setDouble(6, repair.getActualHours());

                int rowsAffected = stmt.executeUpdate();

                if (rowsAffected > 0) {
                    // Получаем сгенерированный ID
                    ResultSet generatedKeys = stmt.getGeneratedKeys();
                    if (generatedKeys.next()) {
                        repair.setId(generatedKeys.getInt(1));

                        // Сохраняем использованные запчасти
                        saveUsedParts(conn, repair);

                        conn.commit();
                        return true;
                    }
                }

                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при создании ремонта: " + e.getMessage());
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Ошибка при откате транзакции: " + rollbackEx.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Ошибка при закрытии соединения: " + e.getMessage());
                }
            }
        }
    }

    public boolean updateRepair(Repair repair) {
        String sql = "UPDATE work_logs SET technician_id = ?, order_id = ?, " +
                "start_time = ?, end_time = ?, work_description = ?, " +
                "hours_spent = ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, repair.getTechnicianId());
                stmt.setInt(2, repair.getOrderId());
                stmt.setTimestamp(3, repair.getStartTime() != null ?
                        Timestamp.valueOf(repair.getStartTime()) : null);
                stmt.setTimestamp(4, repair.getEndTime() != null ?
                        Timestamp.valueOf(repair.getEndTime()) : null);
                stmt.setString(5, repair.getDescription());
                stmt.setDouble(6, repair.getActualHours());
                stmt.setInt(7, repair.getId());

                int rowsAffected = stmt.executeUpdate();

                if (rowsAffected > 0) {
                    // Обновляем использованные запчасти
                    updateUsedParts(conn, repair);

                    conn.commit();
                    return true;
                }

                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при обновлении ремонта: " + e.getMessage());
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Ошибка при откате транзакции: " + rollbackEx.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Ошибка при закрытии соединения: " + e.getMessage());
                }
            }
        }
    }

    public boolean deleteRepair(int id) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Удаляем использованные запчасти
            String deletePartsSql = "DELETE FROM order_parts WHERE repair_id = ?";
            try (PreparedStatement deletePartsStmt = conn.prepareStatement(deletePartsSql)) {
                deletePartsStmt.setInt(1, id);
                deletePartsStmt.executeUpdate();
            }

            // Удаляем ремонт
            String deleteRepairSql = "DELETE FROM work_logs WHERE id = ?";
            try (PreparedStatement deleteRepairStmt = conn.prepareStatement(deleteRepairSql)) {
                deleteRepairStmt.setInt(1, id);
                int rowsAffected = deleteRepairStmt.executeUpdate();

                if (rowsAffected > 0) {
                    conn.commit();
                    return true;
                }

                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при удалении ремонта: " + e.getMessage());
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Ошибка при откате транзакции: " + rollbackEx.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Ошибка при закрытии соединения: " + e.getMessage());
                }
            }
        }
    }

    public boolean completeRepair(int repairId, String result, LocalDateTime endTime) {
        String sql = "UPDATE work_logs SET end_time = ?, work_description = " +
                "CONCAT(work_description, '\nРезультат: ', ?) " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(endTime));
            stmt.setString(2, result);
            stmt.setInt(3, repairId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Ошибка при завершении ремонта: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public double getTotalHoursByTechnician(int technicianId, LocalDate dateFrom, LocalDate dateTo) {
        StringBuilder sql = new StringBuilder(
                "SELECT SUM(hours_spent) FROM work_logs WHERE technician_id = ?"
        );

        List<Object> params = new ArrayList<>();
        params.add(technicianId);

        if (dateFrom != null) {
            sql.append(" AND DATE(start_time) >= ?");
            params.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" AND DATE(start_time) <= ?");
            params.add(Date.valueOf(dateTo));
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при подсчете часов техника: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    public int getRepairCountByTechnician(int technicianId, LocalDate dateFrom, LocalDate dateTo) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM work_logs WHERE technician_id = ?"
        );

        List<Object> params = new ArrayList<>();
        params.add(technicianId);

        if (dateFrom != null) {
            sql.append(" AND DATE(start_time) >= ?");
            params.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" AND DATE(start_time) <= ?");
            params.add(Date.valueOf(dateTo));
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при подсчете ремонтов техника: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    // Приватные вспомогательные методы

    private List<SparePart> getUsedPartsForRepair(int repairId) {
        List<SparePart> parts = new ArrayList<>();
        String sql = "SELECT sp.*, op.quantity as used_quantity " +
                "FROM order_parts op " +
                "JOIN spare_parts sp ON op.part_id = sp.id " +
                "WHERE op.repair_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, repairId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                SparePart part = mapResultSetToSparePart(rs);
                // Можно добавить информацию о количестве, если нужно
                parts.add(part);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении запчастей для ремонта: " + e.getMessage());
            e.printStackTrace();
        }

        return parts;
    }

    private void saveUsedParts(Connection conn, Repair repair) throws SQLException {
        if (repair.getUsedParts() == null || repair.getUsedParts().isEmpty()) {
            return;
        }

        String sql = "INSERT INTO order_parts (order_id, part_id, quantity, unit_price, repair_id) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (SparePart part : repair.getUsedParts()) {
                stmt.setInt(1, repair.getOrderId());
                stmt.setInt(2, part.getId());
                stmt.setInt(3, 1); // Количество - по умолчанию 1
                stmt.setDouble(4, part.getSalePrice());
                stmt.setInt(5, repair.getId());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void updateUsedParts(Connection conn, Repair repair) throws SQLException {
        // Удаляем старые записи
        String deleteSql = "DELETE FROM order_parts WHERE repair_id = ?";
        try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
            deleteStmt.setInt(1, repair.getId());
            deleteStmt.executeUpdate();
        }

        // Добавляем новые
        saveUsedParts(conn, repair);
    }

    private Repair mapResultSetToRepair(ResultSet rs) throws SQLException {
        Repair repair = new Repair();
        repair.setId(rs.getInt("id"));
        repair.setTechnicianId(rs.getInt("technician_id"));
        repair.setOrderId(rs.getInt("order_id"));

        Timestamp startTime = rs.getTimestamp("start_time");
        if (startTime != null) {
            repair.setStartTime(startTime.toLocalDateTime());
        }

        Timestamp endTime = rs.getTimestamp("end_time");
        if (endTime != null) {
            repair.setEndTime(endTime.toLocalDateTime());

            // Рассчитываем затраченные часы
            if (startTime != null) {
                long hours = java.time.Duration.between(
                        startTime.toLocalDateTime(),
                        endTime.toLocalDateTime()
                ).toHours();
                repair.setActualHours(hours);
            }
        }

        repair.setDescription(rs.getString("work_description"));
        repair.setActualHours(rs.getDouble("hours_spent"));

        // Дополнительные поля
        repair.setTechnicianName(rs.getString("technician_name"));
        repair.setOrderNumber(rs.getString("order_number"));
        repair.setDeviceInfo(rs.getString("device_info"));

        return repair;
    }

    private SparePart mapResultSetToSparePart(ResultSet rs) throws SQLException {
        SparePart part = new SparePart();
        part.setId(rs.getInt("id"));
        part.setName(rs.getString("name"));
        part.setCategory(rs.getString("category"));
        part.setManufacturer(rs.getString("manufacturer"));
        part.setPartNumber(rs.getString("part_number"));
        part.setQuantity(rs.getInt("quantity"));
        part.setMinQuantity(rs.getInt("min_quantity"));
        part.setPurchasePrice(rs.getDouble("purchase_price"));
        part.setSalePrice(rs.getDouble("sale_price"));
        part.setSupplier(rs.getString("supplier"));
        part.setLocation(rs.getString("location"));
        part.setDescription(rs.getString("description"));

        Date lastRestocked = rs.getDate("last_restocked");
        if (lastRestocked != null) {
            part.setLastRestocked(lastRestocked.toLocalDate());
        }

        part.setActive(rs.getBoolean("is_active"));

        return part;
    }

    public List<Repair> getActiveRepairs() {
        List<Repair> repairs = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name as technician_name, " +
                "ro.order_number, d.brand || ' ' || d.model as device_info " +
                "FROM work_logs r " +
                "LEFT JOIN users u ON r.technician_id = u.id " +
                "LEFT JOIN repair_orders ro ON r.order_id = ro.id " +
                "LEFT JOIN devices d ON ro.device_id = d.id " +
                "WHERE r.end_time IS NULL " +
                "ORDER BY r.start_time";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                repairs.add(mapResultSetToRepair(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении активных ремонтов: " + e.getMessage());
            e.printStackTrace();
        }

        return repairs;
    }
}