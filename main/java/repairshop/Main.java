package repairshop;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import repairshop.util.DatabaseConnection;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Проверяем подключение к базе данных
            try {
                DatabaseConnection.getConnection();
                System.out.println("✓ База данных подключена успешно!");
            } catch (Exception e) {
                System.err.println("✗ Ошибка подключения к базе данных: " + e.getMessage());
                showErrorMessage("Ошибка базы данных",
                        "Не удалось подключиться к базе данных:\n" + e.getMessage());
                return;
            }

            // Загружаем окно входа - ИСПРАВЛЕННЫЙ ПУТЬ
            System.out.println("Загрузка FXML...");

            // Способ 1: Используя getResourceAsStream с правильным путем
            InputStream fxmlStream = getClass().getResourceAsStream("/login.fxml");

            if (fxmlStream == null) {
                // Для отладки: покажем доступные ресурсы
                System.err.println("Текущий classpath: " + System.getProperty("java.class.path"));
                System.err.println("Пробую найти login.fxml по разным путям...");

                // Попробуем альтернативные пути
                String[] paths = {
                        "login.fxml",          // Без слеша
                        "/login.fxml",         // Слеш в начале
                        "/resources/login.fxml", // Полный путь
                        "src/main/resources/login.fxml" // Абсолютный путь для отладки
                };

                for (String path : paths) {
                    System.out.println("Проверяю путь: " + path);
                    fxmlStream = getClass().getResourceAsStream(path);
                    if (fxmlStream != null) {
                        System.out.println("Найден по пути: " + path);
                        break;
                    }
                }

                if (fxmlStream == null) {
                    // Попробуем загрузить как файл
                    try {
                        File file = new File("src/main/resources/login.fxml");
                        if (file.exists()) {
                            fxmlStream = new FileInputStream(file);
                            System.out.println("Файл найден как файловая система: " + file.getAbsolutePath());
                        } else {
                            throw new RuntimeException("Файл login.fxml не найден ни в classpath, ни в файловой системе");
                        }
                    } catch (FileNotFoundException fnfe) {
                        throw new RuntimeException("Файл login.fxml не найден! Проверьте структуру проекта.", fnfe);
                    }
                }
            }

            FXMLLoader loader = new FXMLLoader();
            Parent root = loader.load(fxmlStream);

            // Настройка сцены
            Scene scene = new Scene(root, 500, 600);

            // Настройка окна
            primaryStage.setTitle("ТехноСервис - Вход в систему");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);

            // Иконка приложения
            try {
                InputStream iconStream = getClass().getResourceAsStream("/wrench.png");
                if (iconStream != null) {
                    Image icon = new Image(iconStream);
                    primaryStage.getIcons().add(icon);
                    System.out.println("✓ Иконка приложения загружена");
                } else {
                    System.out.println("✗ Иконка не найдена");
                }
            } catch (Exception e) {
                System.out.println("✗ Ошибка загрузки иконки: " + e.getMessage());
            }

            primaryStage.show();
            System.out.println("✓ Приложение запущено успешно!");

        } catch (Exception e) {
            System.err.println("✗ Критическая ошибка при запуске приложения:");
            e.printStackTrace();
            showErrorMessage("Ошибка запуска",
                    "Не удалось запустить приложение:\n" + e.getMessage());
        }
    }

    private void showErrorMessage(String title, String message) {
        // Если JavaFX уже инициализирован, можно показать диалог
        try {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        } catch (Exception e) {
            // Если JavaFX не работает, просто выводим в консоль
            System.err.println(title + ": " + message);
        }
    }

    @Override
    public void stop() {
        try {
            DatabaseConnection.closeConnection();
            System.out.println("✓ Подключение к базе данных закрыто");
        } catch (Exception e) {
            System.err.println("✗ Ошибка при закрытии подключения к БД: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        System.out.println("Запуск приложения Управление ремонтной мастерской...");
        System.out.println("Java версия: " + System.getProperty("java.version"));
        System.out.println("JavaFX версия: " + System.getProperty("javafx.version"));

        try {
            launch(args);
        } catch (Exception e) {
            System.err.println("✗ Ошибка в методе main: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
