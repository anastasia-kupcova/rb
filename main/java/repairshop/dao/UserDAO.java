package repairshop.dao;

import repairshop.model.User;
import repairshop.util.DatabaseConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // Аутентификация пользователя
    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");

                if (BCrypt.checkpw(password, storedHash)) {
                    User user = mapResultSetToUser(rs);

                    // Обновляем время последнего входа и сбрасываем счетчик неудачных попыток
                    updateLastLogin(user.getId());
                    resetFailedLoginAttempts(user.getId());

                    return user;
                } else {
                    // Увеличиваем счетчик неудачных попыток
                    incrementFailedLoginAttempts(username);
                }
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при аутентификации пользователя: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    // Получение всех пользователей
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY full_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении списка пользователей: " + e.getMessage());
            e.printStackTrace();
        }

        return users;
    }

    // Получение пользователя по ID
    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении пользователя по ID: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    // Получение пользователя по имени пользователя
    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении пользователя по имени: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    // Создание нового пользователя
    public boolean createUser(User user) {
        String sql = "INSERT INTO users (username, password_hash, email, full_name, " +
                "role, phone, department, position, salary, address, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getFullName());
            stmt.setString(5, user.getRole());
            stmt.setString(6, user.getPhone());
            stmt.setString(7, user.getDepartment());
            stmt.setString(8, user.getPosition());
            stmt.setDouble(9, user.getSalary());
            stmt.setString(10, user.getAddress());
            stmt.setString(11, user.getNotes());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                // Получаем сгенерированный ID
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getInt(1));
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при создании пользователя: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // Обновление пользователя
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET email = ?, full_name = ?, role = ?, phone = ?, " +
                "department = ?, position = ?, salary = ?, address = ?, notes = ?, " +
                "is_active = ?, is_locked = ?, failed_login_attempts = ? " +
                "WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getEmail());
            stmt.setString(2, user.getFullName());
            stmt.setString(3, user.getRole());
            stmt.setString(4, user.getPhone());
            stmt.setString(5, user.getDepartment());
            stmt.setString(6, user.getPosition());
            stmt.setDouble(7, user.getSalary());
            stmt.setString(8, user.getAddress());
            stmt.setString(9, user.getNotes());
            stmt.setBoolean(10, user.isActive());
            stmt.setBoolean(11, user.isLocked());
            stmt.setInt(12, user.getFailedLoginAttempts());
            stmt.setInt(13, user.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Ошибка при обновлении пользователя: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Изменение пароля
    public boolean changePassword(int userId, String newPassword) {
        String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, hashedPassword);
            stmt.setInt(2, userId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Ошибка при изменении пароля: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Удаление пользователя (деактивация)
    public boolean deleteUser(int id) {
        String sql = "UPDATE users SET is_active = FALSE WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Ошибка при удалении пользователя: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Проверка доступности имени пользователя
    public boolean isUsernameAvailable(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) == 0;
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при проверке имени пользователя: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // Получение пользователей по роли
    public List<User> getUsersByRole(String role) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? AND is_active = TRUE ORDER BY full_name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, role);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении пользователей по роли: " + e.getMessage());
            e.printStackTrace();
        }

        return users;
    }

    // Поиск пользователей
    public List<User> searchUsers(String searchTerm, String role, Boolean isActive) {
        List<User> users = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM users WHERE 1=1");

        List<Object> params = new ArrayList<>();

        if (searchTerm != null && !searchTerm.isEmpty()) {
            sql.append(" AND (username LIKE ? OR full_name LIKE ? OR email LIKE ? OR phone LIKE ?)");
            String likeTerm = "%" + searchTerm + "%";
            params.add(likeTerm);
            params.add(likeTerm);
            params.add(likeTerm);
            params.add(likeTerm);
        }

        if (role != null && !role.isEmpty() && !role.equals("Все")) {
            sql.append(" AND role = ?");
            params.add(role);
        }

        if (isActive != null) {
            sql.append(" AND is_active = ?");
            params.add(isActive);
        }

        sql.append(" ORDER BY full_name");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при поиске пользователей: " + e.getMessage());
            e.printStackTrace();
        }

        return users;
    }

    // Получение всех ролей
    public List<String> getAllRoles() {
        List<String> roles = new ArrayList<>();
        String sql = "SELECT DISTINCT role FROM users ORDER BY role";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                roles.add(rs.getString("role"));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении списка ролей: " + e.getMessage());
            e.printStackTrace();
        }

        return roles;
    }

    // Получение всех отделов
    public List<String> getAllDepartments() {
        List<String> departments = new ArrayList<>();
        String sql = "SELECT DISTINCT department FROM users WHERE department IS NOT NULL ORDER BY department";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                departments.add(rs.getString("department"));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении списка отделов: " + e.getMessage());
            e.printStackTrace();
        }

        return departments;
    }

    // Получение статистики пользователей
    public int getUserCount() {
        String sql = "SELECT COUNT(*) FROM users";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при подсчете пользователей: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    public int getUserCountByRole(String role) {
        String sql = "SELECT COUNT(*) FROM users WHERE role = ? AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, role);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при подсчете пользователей по роли: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    // Приватные вспомогательные методы

    private void updateLastLogin(int userId) {
        String sql = "UPDATE users SET last_login = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(2, userId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Ошибка при обновлении времени входа: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void incrementFailedLoginAttempts(String username) {
        String sql = "UPDATE users SET failed_login_attempts = failed_login_attempts + 1 " +
                "WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.executeUpdate();

            // Проверяем, нужно ли заблокировать пользователя
            String checkSql = "SELECT failed_login_attempts FROM users WHERE username = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, username);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next() && rs.getInt("failed_login_attempts") >= 5) {
                    lockUser(username);
                }
            }

        } catch (SQLException e) {
            System.err.println("Ошибка при увеличении счетчика неудачных попыток: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void resetFailedLoginAttempts(int userId) {
        String sql = "UPDATE users SET failed_login_attempts = 0, is_locked = FALSE WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Ошибка при сбросе счетчика неудачных попыток: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void lockUser(String username) {
        String sql = "UPDATE users SET is_locked = TRUE WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Ошибка при блокировке пользователя: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setEmail(rs.getString("email"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(rs.getString("role"));
        user.setPhone(rs.getString("phone"));
        user.setActive(rs.getBoolean("is_active"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) {
            user.setLastLogin(lastLogin.toLocalDateTime());
        }

        user.setDepartment(rs.getString("department"));
        user.setPosition(rs.getString("position"));
        user.setSalary(rs.getDouble("salary"));
        user.setAddress(rs.getString("address"));
        user.setNotes(rs.getString("notes"));
        user.setFailedLoginAttempts(rs.getInt("failed_login_attempts"));
        user.setLocked(rs.getBoolean("is_locked"));

        return user;
    }

    // Разблокировка пользователя
    public boolean unlockUser(int userId) {
        String sql = "UPDATE users SET is_locked = FALSE, failed_login_attempts = 0 WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Ошибка при разблокировке пользователя: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Получение заблокированных пользователей
    public List<User> getLockedUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE is_locked = TRUE ORDER BY full_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении заблокированных пользователей: " + e.getMessage());
            e.printStackTrace();
        }

        return users;
    }

    // Получение неактивных пользователей
    public List<User> getInactiveUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE is_active = FALSE ORDER BY full_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении неактивных пользователей: " + e.getMessage());
            e.printStackTrace();
        }

        return users;
    }

    // Получение пользователей, у которых не было входа более N дней
    public List<User> getUsersWithNoLoginForDays(int days) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE is_active = TRUE AND " +
                "(last_login IS NULL OR last_login < DATE_SUB(NOW(), INTERVAL ? DAY)) " +
                "ORDER BY last_login";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, days);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении пользователей без входа: " + e.getMessage());
            e.printStackTrace();
        }

        return users;
    }
}