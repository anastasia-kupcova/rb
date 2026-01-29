package repairshop.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.sql.DataSource;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DatabaseConnection {
    private static HikariDataSource dataSource;

    static {
        try {
            // Конфигурация пула соединений
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:mysql://localhost:3306/repair_shop?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&useUnicode=true&characterEncoding=UTF-8");            config.setUsername("root");
            config.setPassword("234789%Flol&"); // Ваш пароль MySQL
            config.setDriverClassName("com.mysql.cj.jdbc.Driver");

            // Настройки пула
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(5);
            config.setIdleTimeout(300000); // 5 минут
            config.setConnectionTimeout(30000); // 30 секунд
            config.setMaxLifetime(1800000); // 30 минут
            config.setConnectionTestQuery("SELECT 1");

            // Дополнительные настройки
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");
            config.addDataSourceProperty("useLocalSessionState", "true");
            config.addDataSourceProperty("rewriteBatchedStatements", "true");
            config.addDataSourceProperty("cacheResultSetMetadata", "true");
            config.addDataSourceProperty("cacheServerConfiguration", "true");
            config.addDataSourceProperty("elideSetAutoCommits", "true");
            config.addDataSourceProperty("maintainTimeStats", "false");

            dataSource = new HikariDataSource(config);

            System.out.println("Пул соединений с базой данных инициализирован успешно!");

        } catch (Exception e) {
            System.err.println("Ошибка инициализации пула соединений: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Не удалось инициализировать пул соединений", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public static void closeConnection() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("Пул соединений закрыт.");
        }
    }

    public static DataSource getDataSource() {
        return dataSource;
    }

    public static Connection getSimpleConnection() {
        try {
            Properties properties = new Properties();
            properties.setProperty("user", "root");
            properties.setProperty("password", "234789%Flol&"); // Укажите ваш пароль здесь
            properties.setProperty("useUnicode", "true");
            properties.setProperty("characterEncoding", "UTF-8");
            properties.setProperty("serverTimezone", "UTC");
            properties.setProperty("allowPublicKeyRetrieval", "true"); // Добавьте эту строку
            properties.setProperty("useSSL", "false"); // Добавьте эту строку

            return DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/repair_shop",
                    properties
            );
        } catch (SQLException e) {
            System.err.println("Ошибка подключения к базе данных: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}