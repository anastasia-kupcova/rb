package repairshop.dao;

import repairshop.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FinancialDAO {

    // Получение финансовой статистики
    public Map<String, Object> getFinancialStatistics(LocalDate dateFrom, LocalDate dateTo) {
        Map<String, Object> stats = new HashMap<>();

        // Общая выручка
        stats.put("totalRevenue", getTotalRevenue(dateFrom, dateTo));

        // Затраты на запчасти
        stats.put("partsCost", getPartsCost(dateFrom, dateTo));

        // Зарплаты сотрудников
        stats.put("salaryCost", getSalaryCost(dateFrom, dateTo));

        // Прочие расходы
        stats.put("otherExpenses", getOtherExpenses(dateFrom, dateTo));

        // Прибыль
        double revenue = (double) stats.get("totalRevenue");
        double partsCost = (double) stats.get("partsCost");
        double salaryCost = (double) stats.get("salaryCost");
        double otherExpenses = (double) stats.get("otherExpenses");
        double profit = revenue - partsCost - salaryCost - otherExpenses;
        stats.put("profit", profit);

        // Рентабельность
        double profitability = revenue > 0 ? (profit / revenue) * 100 : 0;
        stats.put("profitability", profitability);

        return stats;
    }

    // Получение общей выручки
    public double getTotalRevenue(LocalDate dateFrom, LocalDate dateTo) {
        StringBuilder sql = new StringBuilder(
                "SELECT SUM(total_cost) FROM repair_orders WHERE status = 'COMPLETED'"
        );

        List<Object> params = new ArrayList<>();

        if (dateFrom != null) {
            sql.append(" AND actual_completion_date >= ?");
            params.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" AND actual_completion_date <= ?");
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
            System.err.println("Ошибка при получении общей выручки: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    // Получение затрат на запчасти
    public double getPartsCost(LocalDate dateFrom, LocalDate dateTo) {
        StringBuilder sql = new StringBuilder(
                "SELECT SUM(op.quantity * sp.purchase_price) " +
                        "FROM order_parts op " +
                        "JOIN repair_orders ro ON op.order_id = ro.id " +
                        "JOIN spare_parts sp ON op.part_id = sp.id " +
                        "WHERE ro.status = 'COMPLETED'"
        );

        List<Object> params = new ArrayList<>();

        if (dateFrom != null) {
            sql.append(" AND ro.actual_completion_date >= ?");
            params.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" AND ro.actual_completion_date <= ?");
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
            System.err.println("Ошибка при получении затрат на запчасти: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    // Получение затрат на зарплаты
    public double getSalaryCost(LocalDate dateFrom, LocalDate dateTo) {
        // В реальном приложении здесь была бы более сложная логика
        // расчета зарплат сотрудников

        // Для демонстрации используем фиксированную сумму
        String sql = "SELECT SUM(salary) FROM users WHERE is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                double totalSalary = rs.getDouble(1);

                // Пропорционально количеству дней в периоде
                if (dateFrom != null && dateTo != null) {
                    long daysInMonth = 30; // Пример: среднее количество дней в месяце
                    long daysInPeriod = java.time.temporal.ChronoUnit.DAYS.between(dateFrom, dateTo) + 1;
                    return totalSalary * (daysInPeriod / (double) daysInMonth);
                }

                return totalSalary;
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении затрат на зарплаты: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    // Получение прочих расходов
    public double getOtherExpenses(LocalDate dateFrom, LocalDate dateTo) {
        StringBuilder sql = new StringBuilder(
                "SELECT SUM(amount) FROM financial_transactions " +
                        "WHERE transaction_type = 'EXPENSE'"
        );

        List<Object> params = new ArrayList<>();

        if (dateFrom != null) {
            sql.append(" AND transaction_date >= ?");
            params.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" AND transaction_date <= ?");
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
            System.err.println("Ошибка при получении прочих расходов: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    // Получение ежемесячной выручки за период
    public Map<String, Double> getMonthlyRevenue(int year) {
        Map<String, Double> monthlyRevenue = new HashMap<>();

        String sql = "SELECT MONTH(actual_completion_date) as month, " +
                "SUM(total_cost) as revenue " +
                "FROM repair_orders " +
                "WHERE YEAR(actual_completion_date) = ? " +
                "AND status = 'COMPLETED' " +
                "GROUP BY MONTH(actual_completion_date) " +
                "ORDER BY month";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, year);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int month = rs.getInt("month");
                double revenue = rs.getDouble("revenue");
                monthlyRevenue.put(String.format("%02d", month), revenue);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении ежемесячной выручки: " + e.getMessage());
            e.printStackTrace();
        }

        // Заполняем отсутствующие месяцы нулями
        for (int month = 1; month <= 12; month++) {
            String key = String.format("%02d", month);
            if (!monthlyRevenue.containsKey(key)) {
                monthlyRevenue.put(key, 0.0);
            }
        }

        return monthlyRevenue;
    }

    // Получение выручки по типам устройств
    public Map<String, Double> getRevenueByDeviceType(LocalDate dateFrom, LocalDate dateTo) {
        Map<String, Double> revenueByType = new HashMap<>();

        StringBuilder sql = new StringBuilder(
                "SELECT d.device_type, SUM(ro.total_cost) as revenue " +
                        "FROM repair_orders ro " +
                        "JOIN devices d ON ro.device_id = d.id " +
                        "WHERE ro.status = 'COMPLETED'"
        );

        List<Object> params = new ArrayList<>();

        if (dateFrom != null) {
            sql.append(" AND ro.actual_completion_date >= ?");
            params.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" AND ro.actual_completion_date <= ?");
            params.add(Date.valueOf(dateTo));
        }

        sql.append(" GROUP BY d.device_type ORDER BY revenue DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String deviceType = rs.getString("device_type");
                double revenue = rs.getDouble("revenue");
                revenueByType.put(deviceType, revenue);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении выручки по типам устройств: " + e.getMessage());
            e.printStackTrace();
        }

        return revenueByType;
    }

    // Получение выручки по сотрудникам
    public Map<String, Double> getRevenueByTechnician(LocalDate dateFrom, LocalDate dateTo) {
        Map<String, Double> revenueByTechnician = new HashMap<>();

        StringBuilder sql = new StringBuilder(
                "SELECT u.full_name, SUM(ro.total_cost) as revenue " +
                        "FROM repair_orders ro " +
                        "JOIN users u ON ro.technician_id = u.id " +
                        "WHERE ro.status = 'COMPLETED' AND u.role = 'TECHNICIAN'"
        );

        List<Object> params = new ArrayList<>();

        if (dateFrom != null) {
            sql.append(" AND ro.actual_completion_date >= ?");
            params.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" AND ro.actual_completion_date <= ?");
            params.add(Date.valueOf(dateTo));
        }

        sql.append(" GROUP BY u.full_name ORDER BY revenue DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String technicianName = rs.getString("full_name");
                double revenue = rs.getDouble("revenue");
                revenueByTechnician.put(technicianName, revenue);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении выручки по сотрудникам: " + e.getMessage());
            e.printStackTrace();
        }

        return revenueByTechnician;
    }

    // Получение статистики платежей
    public Map<String, Integer> getPaymentStatistics(LocalDate dateFrom, LocalDate dateTo) {
        Map<String, Integer> paymentStats = new HashMap<>();

        StringBuilder sql = new StringBuilder(
                "SELECT payment_status, COUNT(*) as count " +
                        "FROM repair_orders WHERE 1=1"
        );

        List<Object> params = new ArrayList<>();

        if (dateFrom != null) {
            sql.append(" AND acceptance_date >= ?");
            params.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" AND acceptance_date <= ?");
            params.add(Date.valueOf(dateTo));
        }

        sql.append(" GROUP BY payment_status");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String status = rs.getString("payment_status");
                int count = rs.getInt("count");
                paymentStats.put(status, count);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении статистики платежей: " + e.getMessage());
            e.printStackTrace();
        }

        return paymentStats;
    }

    // Получение дебиторской задолженности
    public double getAccountsReceivable() {
        String sql = "SELECT SUM(total_cost - paid_amount) FROM repair_orders " +
                "WHERE payment_status IN ('UNPAID', 'PARTIAL')";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении дебиторской задолженности: " + e.getMessage());
            e.printStackTrace();
        }

        return 0;
    }

    // Получение списка заказов с задолженностью
    public List<Map<String, Object>> getOrdersWithDebt() {
        List<Map<String, Object>> ordersWithDebt = new ArrayList<>();

        String sql = "SELECT ro.id, ro.order_number, ro.total_cost, ro.paid_amount, " +
                "ro.total_cost - ro.paid_amount as debt, c.full_name as client_name, " +
                "c.phone as client_phone, ro.acceptance_date " +
                "FROM repair_orders ro " +
                "JOIN clients c ON ro.client_id = c.id " +
                "WHERE ro.payment_status IN ('UNPAID', 'PARTIAL') " +
                "ORDER BY ro.acceptance_date";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Map<String, Object> order = new HashMap<>();
                order.put("id", rs.getInt("id"));
                order.put("order_number", rs.getString("order_number"));
                order.put("total_cost", rs.getDouble("total_cost"));
                order.put("paid_amount", rs.getDouble("paid_amount"));
                order.put("debt", rs.getDouble("debt"));
                order.put("client_name", rs.getString("client_name"));
                order.put("client_phone", rs.getString("client_phone"));
                order.put("acceptance_date", rs.getDate("acceptance_date"));

                ordersWithDebt.add(order);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении заказов с задолженностью: " + e.getMessage());
            e.printStackTrace();
        }

        return ordersWithDebt;
    }

    // Регистрация платежа
    public boolean registerPayment(int orderId, double amount, String paymentMethod, String notes) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Обновляем информацию о заказе
            String updateOrderSql = "UPDATE repair_orders SET paid_amount = paid_amount + ?, " +
                    "payment_status = CASE " +
                    "WHEN (total_cost - (paid_amount + ?)) <= 0 THEN 'PAID' " +
                    "WHEN (paid_amount + ?) > 0 THEN 'PARTIAL' " +
                    "ELSE 'UNPAID' END " +
                    "WHERE id = ?";

            try (PreparedStatement updateStmt = conn.prepareStatement(updateOrderSql)) {
                updateStmt.setDouble(1, amount);
                updateStmt.setDouble(2, amount);
                updateStmt.setDouble(3, amount);
                updateStmt.setInt(4, orderId);
                updateStmt.executeUpdate();
            }

            // Регистрируем финансовую операцию
            String insertTransactionSql = "INSERT INTO financial_transactions " +
                    "(transaction_date, transaction_type, amount, " +
                    "description, order_id, category) " +
                    "VALUES (?, 'INCOME', ?, ?, ?, 'PAYMENT')";

            try (PreparedStatement insertStmt = conn.prepareStatement(insertTransactionSql)) {
                insertStmt.setDate(1, Date.valueOf(LocalDate.now()));
                insertStmt.setDouble(2, amount);
                insertStmt.setString(3, "Оплата заказа " + orderId + ". Способ: " + paymentMethod + ". " + notes);
                insertStmt.setInt(4, orderId);
                insertStmt.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Ошибка при регистрации платежа: " + e.getMessage());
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

    // Регистрация расхода
    public boolean registerExpense(double amount, String category, String description) {
        String sql = "INSERT INTO financial_transactions " +
                "(transaction_date, transaction_type, amount, description, category) " +
                "VALUES (?, 'EXPENSE', ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(LocalDate.now()));
            stmt.setDouble(2, amount);
            stmt.setString(3, description);
            stmt.setString(4, category);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Ошибка при регистрации расхода: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Получение списка финансовых операций
    public List<Map<String, Object>> getFinancialTransactions(LocalDate dateFrom, LocalDate dateTo,
                                                              String transactionType) {
        List<Map<String, Object>> transactions = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT ft.*, ro.order_number, c.full_name as client_name " +
                        "FROM financial_transactions ft " +
                        "LEFT JOIN repair_orders ro ON ft.order_id = ro.id " +
                        "LEFT JOIN clients c ON ro.client_id = c.id " +
                        "WHERE 1=1"
        );

        List<Object> params = new ArrayList<>();

        if (dateFrom != null) {
            sql.append(" AND ft.transaction_date >= ?");
            params.add(Date.valueOf(dateFrom));
        }

        if (dateTo != null) {
            sql.append(" AND ft.transaction_date <= ?");
            params.add(Date.valueOf(dateTo));
        }

        if (transactionType != null && !transactionType.isEmpty() && !transactionType.equals("Все")) {
            sql.append(" AND ft.transaction_type = ?");
            params.add(transactionType);
        }

        sql.append(" ORDER BY ft.transaction_date DESC, ft.id DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> transaction = new HashMap<>();
                transaction.put("id", rs.getInt("id"));
                transaction.put("transaction_date", rs.getDate("transaction_date"));
                transaction.put("transaction_type", rs.getString("transaction_type"));
                transaction.put("amount", rs.getDouble("amount"));
                transaction.put("description", rs.getString("description"));
                transaction.put("category", rs.getString("category"));
                transaction.put("order_number", rs.getString("order_number"));
                transaction.put("client_name", rs.getString("client_name"));

                transactions.add(transaction);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при получении финансовых операций: " + e.getMessage());
            e.printStackTrace();
        }

        return transactions;
    }
}