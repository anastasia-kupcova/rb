package repairshop.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import repairshop.model.User;

import java.io.IOException;
import java.time.LocalDate;

public class MainController {

    @FXML private BorderPane mainPane;
    @FXML private VBox sideMenu;
    @FXML private Button ordersBtn;
    @FXML private Button partsBtn;
    @FXML private Button employeesBtn;
    @FXML private Button clientsBtn;
    @FXML private Button statisticsBtn;
    @FXML private Label userLabel;
    @FXML private Label notificationsLabel;

    private User currentUser;

    @FXML
    private void initialize() {
        // Устанавливаем обработчики для меню - ИСПРАВЛЕННЫЕ ИМЕНА МЕТОДОВ
        ordersBtn.setOnAction(e -> handleOrders());
        partsBtn.setOnAction(e -> handleParts());
        employeesBtn.setOnAction(e -> handleEmployees());
        clientsBtn.setOnAction(e -> handleClients());
        statisticsBtn.setOnAction(e -> handleStatistics());

        // По умолчанию загружаем заказы
        loadContent("/orders.fxml");
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (user != null && userLabel != null) {
            userLabel.setText(user.getFullName() + " (" + user.getRole() + ")");
        }
    }

    @FXML
    private void handleOrders() {
        try {
            loadContent("/orders.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleParts() {
        loadContent("/parts.fxml");
        setActiveButton(partsBtn);
    }

    @FXML
    private void handleEmployees() {
        loadContent("/employees.fxml");
        setActiveButton(employeesBtn);
    }

    @FXML
    private void handleClients() {
        loadContent("/clients.fxml");
        setActiveButton(clientsBtn);
    }

    @FXML
    private void handleStatistics() {
        loadContent("/statistics.fxml");
        setActiveButton(statisticsBtn);
    }

    private void loadContent(String fxmlPath) {
        try {
            System.out.println("Попытка загрузить: " + fxmlPath);
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent content = loader.load();
            mainPane.setCenter(content);
            System.out.println("FXML загружен: " + fxmlPath);
        } catch (Exception e) {
            System.err.println("❌ Ошибка загрузки FXML: " + fxmlPath);
            e.printStackTrace(); // ← это ключевое
            mainPane.setCenter(createErrorPlaceholder(fxmlPath, e.getMessage()));
        }
    }

    private Parent createPlaceholder(String fxmlName) {
        VBox placeholder = new VBox(20);
        placeholder.setPadding(new javafx.geometry.Insets(20));
        placeholder.setAlignment(javafx.geometry.Pos.CENTER);

        Label title = new Label("Раздел в разработке");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

        Label info = new Label(fxmlName);
        info.setStyle("-fx-text-fill: #95a5a6;");

        Label message = new Label("Данный раздел будет доступен в следующих версиях");
        message.setStyle("-fx-text-fill: #bdc3c7;");

        placeholder.getChildren().addAll(title, info, message);
        return placeholder;
    }

    private Parent createErrorPlaceholder(String fxmlName, String error) {
        VBox placeholder = new VBox(20);
        placeholder.setPadding(new javafx.geometry.Insets(20));
        placeholder.setAlignment(javafx.geometry.Pos.CENTER);

        Label title = new Label("Ошибка загрузки");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");

        Label info = new Label("Файл: " + fxmlName);
        info.setStyle("-fx-text-fill: #c0392b;");

        Label message = new Label("Ошибка: " + error);
        message.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");

        Button reloadButton = new Button("Повторить загрузку");
        reloadButton.setOnAction(e -> loadContent(fxmlName));

        placeholder.getChildren().addAll(title, info, message, reloadButton);
        return placeholder;
    }

    private void setActiveButton(Button activeButton) {
        // Сбрасываем стили всех кнопок
        String defaultStyle = "-fx-background-color: transparent; -fx-text-fill: #ecf0f1; -fx-font-size: 14px; -fx-alignment: CENTER_LEFT; -fx-padding: 12 15;";
        ordersBtn.setStyle(defaultStyle);
        partsBtn.setStyle(defaultStyle);
        employeesBtn.setStyle(defaultStyle);
        clientsBtn.setStyle(defaultStyle);
        statisticsBtn.setStyle(defaultStyle);

        // Устанавливаем активный стиль
        String activeStyle = "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: CENTER_LEFT; -fx-padding: 12 15;";
        if (activeButton != null) {
            activeButton.setStyle(activeStyle);
        }
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) mainPane.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Вход - ТехноСервис");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Ошибка выхода", "Не удалось загрузить окно входа");
        }
    }

    @FXML
    private void handleSettings() {
        showInfo("Настройки", "Раздел настроек будет доступен в следующих версиях");
    }

    @FXML
    private void handleReports() {
        showInfo("Отчеты", "Раздел отчетов будет доступен в следующих версиях");
    }

    @FXML
    private void showNotifications() {
        showInfo("Уведомления", "Нет новых уведомлений");
    }

    private void showInfo(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}