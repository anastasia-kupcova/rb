package repairshop.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.geometry.Insets;
import javafx.scene.layout.VBox;
import repairshop.dao.OrderDAO;
import repairshop.model.Order;
import repairshop.controller.dialogs.OrderDialogController;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import java.io.IOException;

public class OrdersController implements Initializable {

    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, String> orderNumberColumn;
    @FXML private TableColumn<Order, String> clientColumn;
    @FXML private TableColumn<Order, String> deviceColumn;
    @FXML private TableColumn<Order, LocalDate> dateColumn;
    @FXML private TableColumn<Order, String> statusColumn;
    @FXML private TableColumn<Order, Double> costColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private DatePicker dateFromPicker;
    @FXML private DatePicker dateToPicker;

    @FXML private Label totalOrdersLabel;
    @FXML private Label inProgressLabel;
    @FXML private Label waitingPartsLabel;

    @FXML private TextArea detailsArea;
    @FXML private VBox quickActionsPanel;

    private ObservableList<Order> ordersList = FXCollections.observableArrayList();
    private OrderDAO orderDAO = new OrderDAO();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        loadOrders();
        setupFilters();
        setupStatistics();
        setupTableSelectionListener();
    }

    private void setupTableColumns() {
        orderNumberColumn.setCellValueFactory(new PropertyValueFactory<>("orderNumber"));
        clientColumn.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        deviceColumn.setCellValueFactory(new PropertyValueFactory<>("deviceInfo"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("acceptanceDate"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        costColumn.setCellValueFactory(new PropertyValueFactory<>("totalCost"));

        // Форматирование стоимости
        costColumn.setCellFactory(column -> new TableCell<Order, Double>() {
            @Override
            protected void updateItem(Double cost, boolean empty) {
                super.updateItem(cost, empty);
                if (empty || cost == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f руб.", cost));
                }
            }
        });

        // Форматирование статуса
        statusColumn.setCellFactory(column -> new TableCell<Order, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                } else {
                    setText(getStatusDisplay(status));
                }
            }

            private String getStatusDisplay(String status) {
                switch (status) {
                    case "NEW": return "Новый";
                    case "DIAGNOSIS": return "Диагностика";
                    case "WAITING_PARTS": return "Ожидает запчастей";
                    case "IN_PROGRESS": return "В работе";
                    case "TESTING": return "Тестирование";
                    case "READY": return "Готов";
                    case "COMPLETED": return "Завершен";
                    case "CANCELLED": return "Отменен";
                    default: return status;
                }
            }
        });
    }

    private void loadOrders() {
        ordersList.clear();
        ordersList.addAll(orderDAO.getAllOrders());
        ordersTable.setItems(ordersList);
    }

    private void setupFilters() {
        statusFilter.getItems().addAll(
                "Все", "NEW", "DIAGNOSIS", "WAITING_PARTS",
                "IN_PROGRESS", "TESTING", "READY", "COMPLETED", "CANCELLED"
        );
        statusFilter.setValue("Все");

        // Устанавливаем даты по умолчанию (последние 30 дней)
        dateFromPicker.setValue(LocalDate.now().minusDays(30));
        dateToPicker.setValue(LocalDate.now());
    }

    private void setupStatistics() {
        int total = ordersList.size();
        int inProgress = (int) ordersList.stream()
                .filter(order -> "IN_PROGRESS".equals(order.getStatus()))
                .count();
        int waiting = (int) ordersList.stream()
                .filter(order -> "WAITING_PARTS".equals(order.getStatus()))
                .count();

        totalOrdersLabel.setText(String.valueOf(total));
        inProgressLabel.setText(String.valueOf(inProgress));
        waitingPartsLabel.setText(String.valueOf(waiting));
    }

    private void setupTableSelectionListener() {
        ordersTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        showOrderDetails(newValue);
                        updateQuickActions(newValue);
                    }
                }
        );
    }

    private void showOrderDetails(Order order) {
        StringBuilder details = new StringBuilder();
        details.append("Заказ №: ").append(order.getOrderNumber()).append("\n");
        details.append("Клиент: ").append(order.getClientName()).append("\n");
        details.append("Устройство: ").append(order.getDeviceInfo()).append("\n");
        details.append("Проблема: ").append(order.getProblemDescription()).append("\n");
        details.append("Дата приема: ").append(order.getAcceptanceDate()).append("\n");
        details.append("Статус: ").append(getStatusDisplay(order.getStatus())).append("\n");
        details.append("Стоимость: ").append(String.format("%.2f руб.", order.getTotalCost())).append("\n");

        if (order.getDiagnosis() != null && !order.getDiagnosis().isEmpty()) {
            details.append("\nДиагностика:\n").append(order.getDiagnosis()).append("\n");
        }

        if (order.getNotes() != null && !order.getNotes().isEmpty()) {
            details.append("\nПримечания:\n").append(order.getNotes());
        }

        detailsArea.setText(details.toString());
    }

    private String getStatusDisplay(String status) {
        switch (status) {
            case "NEW": return "Новый";
            case "DIAGNOSIS": return "Диагностика";
            case "WAITING_PARTS": return "Ожидает запчастей";
            case "IN_PROGRESS": return "В работе";
            case "TESTING": return "Тестирование";
            case "READY": return "Готов";
            case "COMPLETED": return "Завершен";
            case "CANCELLED": return "Отменен";
            default: return status;
        }
    }

    private void updateQuickActions(Order order) {
        quickActionsPanel.getChildren().clear();

        String status = order.getStatus();

        if ("NEW".equals(status)) {
            quickActionsPanel.getChildren().add(
                    createActionButton("Начать диагностику", "#3498db", e -> startDiagnosis(order))
            );
        } else if ("DIAGNOSIS".equals(status)) {
            quickActionsPanel.getChildren().add(
                    createActionButton("Завершить диагностику", "#3498db", e -> completeDiagnosis(order))
            );
        } else if ("WAITING_PARTS".equals(status)) {
            quickActionsPanel.getChildren().add(
                    createActionButton("Запчасти получены", "#27ae60", e -> partsReceived(order))
            );
        } else if ("IN_PROGRESS".equals(status)) {
            quickActionsPanel.getChildren().add(
                    createActionButton("Завершить ремонт", "#27ae60", e -> completeRepair(order))
            );
        } else if ("TESTING".equals(status)) {
            quickActionsPanel.getChildren().add(
                    createActionButton("Тестирование пройдено", "#27ae60", e -> testingPassed(order))
            );
        } else if ("READY".equals(status)) {
            quickActionsPanel.getChildren().add(
                    createActionButton("Выдать клиенту", "#2ecc71", e -> issueToClient(order))
            );
        }

        // Общие действия
        quickActionsPanel.getChildren().add(
                createActionButton("Добавить запчасти", "#9b59b6", e -> addParts(order))
        );
        quickActionsPanel.getChildren().add(
                createActionButton("Изменить статус", "#f39c12", e -> changeStatus(order))
        );
        quickActionsPanel.getChildren().add(
                createActionButton("Добавить примечание", "#34495e", e -> addNote(order))
        );
    }

    private Button createActionButton(String text, String color, javafx.event.EventHandler<javafx.event.ActionEvent> handler) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold;");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(handler);
        return button;
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        String status = "Все".equals(statusFilter.getValue()) ? null : statusFilter.getValue();
        LocalDate from = dateFromPicker.getValue();
        LocalDate to = dateToPicker.getValue();

        ordersList.clear();
        ordersList.addAll(orderDAO.searchOrders(searchTerm, status, from, to));
        setupStatistics();
    }

    @FXML
    private void handleAddOrder() {
        showOrderDialog(null);
    }

    @FXML
    private void handleEditOrder() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showOrderDialog(selected);
        } else {
            showAlert("Выберите заказ для редактирования", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleChangeStatus() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showStatusDialog(selected);
        } else {
            showAlert("Выберите заказ для изменения статуса", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handlePrint() {
        Order selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            printOrder(selected);
        } else {
            showAlert("Выберите заказ для печати", Alert.AlertType.WARNING);
        }
    }

    private void showOrderDialog(Order order) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/repairshop/view/dialog/order_dialog.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle(order == null ? "Добавить заказ" : "Редактировать заказ");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(ordersTable.getScene().getWindow());

            Scene scene = new Scene(loader.load());
            dialogStage.setScene(scene);

            OrderDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            if (order != null) {
                controller.setOrder(order);
            }

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                Order updatedOrder = controller.getOrder();
                boolean success;
                if (order == null) {
                    // Новый заказ
                    success = orderDAO.createOrder(updatedOrder);
                    if (success) {
                        loadOrders();
                        showAlert("Заказ успешно добавлен", Alert.AlertType.INFORMATION);
                    } else {
                        showAlert("Ошибка при добавлении заказа", Alert.AlertType.ERROR);
                    }
                } else {
                    // Редактирование
                    updatedOrder.setId(order.getId());
                    success = orderDAO.updateOrder(updatedOrder);
                    if (success) {
                        loadOrders();
                        showAlert("Заказ успешно обновлен", Alert.AlertType.INFORMATION);
                    } else {
                        showAlert("Ошибка при обновлении заказа", Alert.AlertType.ERROR);
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка при открытии диалога: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showStatusDialog(Order order) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Изменение статуса заказа");
        dialog.setHeaderText("Заказ №" + order.getOrderNumber());

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll(
                "NEW", "DIAGNOSIS", "WAITING_PARTS", "IN_PROGRESS",
                "TESTING", "READY", "COMPLETED", "CANCELLED"
        );
        statusCombo.setValue(order.getStatus());

        VBox vbox = new VBox(10, new Label("Новый статус:"), statusCombo);
        vbox.setPadding(new Insets(20));
        dialog.getDialogPane().setContent(vbox);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return statusCombo.getValue();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(newStatus -> {
            order.setStatus(newStatus);
            if (orderDAO.updateOrder(order)) {
                loadOrders();
                showAlert("Статус заказа обновлен", Alert.AlertType.INFORMATION);
            } else {
                showAlert("Ошибка при обновлении статуса", Alert.AlertType.ERROR);
            }
        });
    }

    private void printOrder(Order order) {
        // Реализация печати заказа
        showAlert("Печать заказа №" + order.getOrderNumber(), Alert.AlertType.INFORMATION);
    }

    // Методы для быстрых действий
    private void startDiagnosis(Order order) {
        order.setStatus("DIAGNOSIS");
        if (orderDAO.updateOrder(order)) {
            loadOrders();
            showAlert("Диагностика начата", Alert.AlertType.INFORMATION);
        }
    }

    private void completeDiagnosis(Order order) {
        showDiagnosisDialog(order);
    }

    private void showDiagnosisDialog(Order order) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Диагностика заказа");
        dialog.setHeaderText("Заказ №" + order.getOrderNumber());

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextArea diagnosisArea = new TextArea(order.getDiagnosis());
        diagnosisArea.setPromptText("Введите результаты диагностики...");
        diagnosisArea.setPrefRowCount(5);

        VBox vbox = new VBox(10, new Label("Результаты диагностики:"), diagnosisArea);
        vbox.setPadding(new Insets(20));
        dialog.getDialogPane().setContent(vbox);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return diagnosisArea.getText();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(diagnosis -> {
            order.setDiagnosis(diagnosis);
            order.setStatus("WAITING_PARTS");
            if (orderDAO.updateOrder(order)) {
                loadOrders();
                showAlert("Диагностика завершена", Alert.AlertType.INFORMATION);
            }
        });
    }

    private void partsReceived(Order order) {
        order.setStatus("IN_PROGRESS");
        if (orderDAO.updateOrder(order)) {
            loadOrders();
            showAlert("Статус обновлен", Alert.AlertType.INFORMATION);
        }
    }

    private void completeRepair(Order order) {
        order.setStatus("TESTING");
        if (orderDAO.updateOrder(order)) {
            loadOrders();
            showAlert("Ремонт завершен", Alert.AlertType.INFORMATION);
        }
    }

    private void testingPassed(Order order) {
        order.setStatus("READY");
        if (orderDAO.updateOrder(order)) {
            loadOrders();
            showAlert("Тестирование пройдено", Alert.AlertType.INFORMATION);
        }
    }

    private void issueToClient(Order order) {
        order.setStatus("COMPLETED");
        order.setActualCompletionDate(LocalDate.now());
        if (orderDAO.updateOrder(order)) {
            loadOrders();
            showAlert("Заказ выдан клиенту", Alert.AlertType.INFORMATION);
        }
    }

    private void addParts(Order order) {
        showAlert("Добавление запчастей для заказа №" + order.getOrderNumber(), Alert.AlertType.INFORMATION);
    }

    private void changeStatus(Order order) {
        showStatusDialog(order);
    }

    private void addNote(Order order) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Добавить примечание");
        dialog.setHeaderText("Заказ №" + order.getOrderNumber());

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextArea noteArea = new TextArea(order.getNotes());
        noteArea.setPromptText("Введите примечание...");
        noteArea.setPrefRowCount(3);

        VBox vbox = new VBox(10, new Label("Примечание:"), noteArea);
        vbox.setPadding(new Insets(20));
        dialog.getDialogPane().setContent(vbox);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return noteArea.getText();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(note -> {
            order.setNotes(note);
            if (orderDAO.updateOrder(order)) {
                loadOrders();
                showAlert("Примечание добавлено", Alert.AlertType.INFORMATION);
            }
        });
    }

    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}