package repairshop.dao;

import repairshop.model.SparePart;
import repairshop.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SparePartDAO {

    public List<SparePart> getAllParts() {
        List<SparePart> parts = new ArrayList<>();
        String sql = "SELECT * FROM spare_parts WHERE is_active = TRUE ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                parts.add(mapResultSetToPart(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return parts;
    }

    public SparePart getPartById(int id) {
        String sql = "SELECT * FROM spare_parts WHERE id = ? AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToPart(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean createPart(SparePart part) {
        String sql = "INSERT INTO spare_parts (name, category, manufacturer, part_number, " +
                "quantity, min_quantity, purchase_price, sale_price, supplier, " +
                "location, description, last_restocked) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, part.getName());
            stmt.setString(2, part.getCategory());
            stmt.setString(3, part.getManufacturer());
            stmt.setString(4, part.getPartNumber());
            stmt.setInt(5, part.getQuantity());
            stmt.setInt(6, part.getMinQuantity());
            stmt.setDouble(7, part.getPurchasePrice());
            stmt.setDouble(8, part.getSalePrice());
            stmt.setString(9, part.getSupplier());
            stmt.setString(10, part.getLocation());
            stmt.setString(11, part.getDescription());
            stmt.setDate(12, Date.valueOf(part.getLastRestocked()));

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePart(SparePart part) {
        String sql = "UPDATE spare_parts SET name = ?, category = ?, manufacturer = ?, " +
                "part_number = ?, quantity = ?, min_quantity = ?, purchase_price = ?, " +
                "sale_price = ?, supplier = ?, location = ?, description = ?, " +
                "last_restocked = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, part.getName());
            stmt.setString(2, part.getCategory());
            stmt.setString(3, part.getManufacturer());
            stmt.setString(4, part.getPartNumber());
            stmt.setInt(5, part.getQuantity());
            stmt.setInt(6, part.getMinQuantity());
            stmt.setDouble(7, part.getPurchasePrice());
            stmt.setDouble(8, part.getSalePrice());
            stmt.setString(9, part.getSupplier());
            stmt.setString(10, part.getLocation());
            stmt.setString(11, part.getDescription());
            stmt.setDate(12, Date.valueOf(part.getLastRestocked()));
            stmt.setInt(13, part.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deletePart(int id) {
        String sql = "UPDATE spare_parts SET is_active = FALSE WHERE id = ?";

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

    public List<SparePart> searchParts(String searchTerm, String category, boolean lowStockOnly) {
        List<SparePart> parts = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT * FROM spare_parts WHERE is_active = TRUE"
        );

        List<Object> params = new ArrayList<>();

        if (searchTerm != null && !searchTerm.isEmpty()) {
            sql.append(" AND (name LIKE ? OR part_number LIKE ? OR manufacturer LIKE ?)");
            String likeTerm = "%" + searchTerm + "%";
            params.add(likeTerm);
            params.add(likeTerm);
            params.add(likeTerm);
        }

        if (category != null && !category.equals("Все категории")) {
            sql.append(" AND category = ?");
            params.add(category);
        }

        if (lowStockOnly) {
            sql.append(" AND quantity <= min_quantity");
        }

        sql.append(" ORDER BY name");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                parts.add(mapResultSetToPart(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return parts;
    }

    public boolean updateQuantity(int partId, int quantityChange) {
        String sql = "UPDATE spare_parts SET quantity = quantity + ?, " +
                "last_restocked = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantityChange);
            stmt.setDate(2, Date.valueOf(LocalDate.now()));
            stmt.setInt(3, partId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<SparePart> getLowStockParts() {
        List<SparePart> parts = new ArrayList<>();
        String sql = "SELECT * FROM spare_parts WHERE quantity <= min_quantity AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                parts.add(mapResultSetToPart(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return parts;
    }

    public double getTotalInventoryValue() {
        String sql = "SELECT SUM(quantity * purchase_price) FROM spare_parts WHERE is_active = TRUE";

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

    public int getTotalPartCount() {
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

    public int getLowStockCount() {
        String sql = "SELECT COUNT(*) FROM spare_parts WHERE quantity <= min_quantity AND is_active = TRUE";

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

    private SparePart mapResultSetToPart(ResultSet rs) throws SQLException {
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

    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM spare_parts WHERE is_active = TRUE ORDER BY category";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categories;
    }
}