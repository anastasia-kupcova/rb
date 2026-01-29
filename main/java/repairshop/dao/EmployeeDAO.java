package repairshop.dao;

import repairshop.model.Employee;
import repairshop.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role IN ('TECHNICIAN', 'MANAGER', 'ADMIN') " +
                "AND is_active = TRUE ORDER BY full_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return employees;
    }

    public int getOnLeaveCount() {
        String sql = "SELECT COUNT(*) FROM users WHERE role IN ('TECHNICIAN', 'MANAGER', 'ADMIN') " +
                "AND is_active = TRUE AND status = 'VACATION'";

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

    public List<String[]> getWorkSchedule() {
        List<String[]> schedule = new ArrayList<>();
        // Временная реализация для демонстрации
        schedule.add(new String[]{"Смирнов А.", "9:00 - 18:00"});
        schedule.add(new String[]{"Козлова И.", "10:00 - 19:00"});
        schedule.add(new String[]{"Волков Д.", "8:00 - 17:00"});
        return schedule;
    }

    public List<String[]> getEmployeeStats(int employeeId) {
        List<String[]> stats = new ArrayList<>();
        // Временная реализация для демонстрации
        stats.add(new String[]{"Выполнено за месяц", "24 заказа"});
        stats.add(new String[]{"Рейтинг", "4.8/5"});
        stats.add(new String[]{"Текущие задачи", "3 активных"});
        return stats;
    }

    public boolean createEmployee(Employee employee) {
        String sql = "INSERT INTO users (full_name, phone, email, role, username, password, is_active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, employee.getFullName());
            stmt.setString(2, employee.getPhone());
            stmt.setString(3, employee.getEmail());
            stmt.setString(4, employee.getPosition());

            // Генерируем username из email
            String username = employee.getEmail() != null && !employee.getEmail().isEmpty()
                    ? employee.getEmail().split("@")[0]
                    : "user" + System.currentTimeMillis();
            stmt.setString(5, username);

            // Устанавливаем дефолтный пароль
            stmt.setString(6, "password123"); // В реальном приложении пароль должен хешироваться
            stmt.setBoolean(7, true);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                // Получаем сгенерированный ID
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        employee.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public Employee getEmployeeById(int id) {
        String sql = "SELECT * FROM users WHERE id = ? AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToEmployee(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Employee> getTechnicians() {
        List<Employee> technicians = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'TECHNICIAN' AND is_active = TRUE ORDER BY full_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                technicians.add(mapResultSetToEmployee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return technicians;
    }

    public boolean updateEmployee(Employee employee) {
        String sql = "UPDATE users SET full_name = ?, phone = ?, email = ?, " +
                "role = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, employee.getFullName());
            stmt.setString(2, employee.getPhone());
            stmt.setString(3, employee.getEmail());
            stmt.setString(4, employee.getPosition()); // role сохраняем как position
            stmt.setInt(5, employee.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteEmployee(int id) {
        String sql = "UPDATE users SET is_active = FALSE WHERE id = ?";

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

    public int getEmployeeCount() {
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

    public List<Employee> searchEmployees(String searchTerm) {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE (full_name LIKE ? OR phone LIKE ? OR email LIKE ?) " +
                "AND role IN ('TECHNICIAN', 'MANAGER', 'ADMIN') AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String likeTerm = "%" + searchTerm + "%";
            stmt.setString(1, likeTerm);
            stmt.setString(2, likeTerm);
            stmt.setString(3, likeTerm);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return employees;
    }

    public void updateEmployeeStats(int employeeId, double hoursWorked) {
        String sql = "UPDATE users SET last_login = ? WHERE id = ?";
        // В реальном приложении здесь была бы более сложная логика учета рабочего времени

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(1, Timestamp.valueOf(java.time.LocalDateTime.now()));
            stmt.setInt(2, employeeId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setId(rs.getInt("id"));
        employee.setFullName(rs.getString("full_name"));
        employee.setPosition(rs.getString("role"));
        employee.setPhone(rs.getString("phone"));
        employee.setEmail(rs.getString("email"));

        // Для демонстрации устанавливаем фиксированные значения
        employee.setHourlyRate(500); // Ставка в час
        employee.setHoursWorked(160); // Отработанные часы за месяц
        employee.calculateSalary(); // Рассчитываем зарплату

        Date hireDate = rs.getDate("created_at");
        if (hireDate != null) {
            employee.setHireDate(hireDate.toLocalDate());
        }

        employee.setActive(rs.getBoolean("is_active"));

        return employee;
    }

    public int getActiveTechniciansCount() {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'TECHNICIAN' AND is_active = TRUE";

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

    public List<String> getAllPositions() {
        List<String> positions = new ArrayList<>();
        String sql = "SELECT DISTINCT role FROM users WHERE is_active = TRUE ORDER BY role";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                positions.add(rs.getString("role"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return positions;
    }
}