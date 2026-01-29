package repairshop.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.layout.GridPane;
import repairshop.controller.dialogs.DeviceDialogController;
import repairshop.dao.ClientDAO;
import repairshop.dao.DeviceDAO;
import repairshop.model.Client;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import repairshop.model.Device;

import java.io.IOException;

public class ClientsController implements Initializable {

    @FXML private TableView<Client> clientsTable;
    @FXML private TableColumn<Client, String> nameColumn;
    @FXML private TableColumn<Client, String> phoneColumn;
    @FXML private TableColumn<Client, String> emailColumn;
    @FXML private TableColumn<Client, Integer> ordersColumn;
    @FXML private TableColumn<Client, Double> spentColumn;
    @FXML private TableColumn<Client, String> typeColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> typeFilter;
    @FXML private ComboBox<String> sortCombo;

    @FXML private Label totalClientsLabel;
    @FXML private Label regularClientsLabel;
    @FXML private Label newClientsLabel;

    @FXML private Label detailNameLabel;
    @FXML private Label detailTypeLabel;
    @FXML private Label detailIdLabel;
    @FXML private Label detailPhoneLabel;
    @FXML private Label detailEmailLabel;
    @FXML private Label detailAddressLabel;
    @FXML private Label detailRegDateLabel;
    @FXML private Label detailTotalOrdersLabel;
    @FXML private Label detailTotalSpentLabel;
    @FXML private Label detailAvgOrderLabel;
    @FXML private Label detailLastOrderLabel;
    @FXML private TextArea detailNotesArea;

    @FXML private TableView<?> orderHistoryTable;

    private ObservableList<Client> clientsList = FXCollections.observableArrayList();
    private ClientDAO clientDAO = new ClientDAO();
    private DeviceDAO deviceDAO = new DeviceDAO();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupFilters();
        loadClients();
        setupStatistics();
        setupTableSelectionListener();
    }

    private void setupTableColumns() {
        nameColumn.setCellValueFactory(cellData -> cellData.getValue().fullNameProperty());
        phoneColumn.setCellValueFactory(cellData -> cellData.getValue().phoneProperty());
        emailColumn.setCellValueFactory(cellData -> cellData.getValue().emailProperty());
        ordersColumn.setCellValueFactory(cellData -> cellData.getValue().totalOrdersProperty().asObject());
        spentColumn.setCellValueFactory(cellData -> cellData.getValue().totalSpentProperty().asObject());
        typeColumn.setCellValueFactory(cellData -> cellData.getValue().clientTypeProperty());

        // Форматирование суммы
        spentColumn.setCellFactory(column -> new TableCell<Client, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f руб.", amount));
                }
            }
        });
    }

    private void setupFilters() {
        typeFilter.getItems().addAll(
                "Все клиенты", "Постоянные", "Новые", "Юридические лица"
        );
        typeFilter.setValue("Все клиенты");

        sortCombo.getItems().addAll(
                "По дате регистрации",
                "По количеству заказов",
                "По сумме заказов",
                "По алфавиту"
        );
        sortCombo.setValue("По дате регистрации");
    }

    private void loadClients() {
        clientsList.clear();
        clientsList.addAll(clientDAO.getAllClients());
        clientsTable.setItems(clientsList);
    }

    private void setupStatistics() {
        int total = clientDAO.getTotalClientCount();
        int regular = clientDAO.getClientCountByType("REGULAR");
        int newClients = clientDAO.getClientCountByType("NEW");

        totalClientsLabel.setText(String.valueOf(total));
        regularClientsLabel.setText(String.valueOf(regular));
        newClientsLabel.setText(String.valueOf(newClients));
    }

    private void setupTableSelectionListener() {
        clientsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        showClientDetails(newValue);
                        loadOrderHistory(newValue.getId());
                    }
                }
        );
    }

    private void showClientDetails(Client client) {
        detailNameLabel.setText(client.getFullName());
        detailTypeLabel.setText(getClientTypeDisplay(client.getClientType()));
        detailIdLabel.setText("Клиент #" + client.getId());
        detailPhoneLabel.setText(client.getPhone());
        detailEmailLabel.setText(client.getEmail() != null ? client.getEmail() : "Не указан");
        detailAddressLabel.setText(client.getAddress() != null ? client.getAddress() : "Не указан");
        detailRegDateLabel.setText(client.getRegistrationDate().toString());
        detailTotalOrdersLabel.setText(String.valueOf(client.getTotalOrders()));
        detailTotalSpentLabel.setText(String.format("%.2f руб.", client.getTotalSpent()));

        double avgOrder = client.getTotalOrders() > 0 ?
                client.getTotalSpent() / client.getTotalOrders() : 0;
        detailAvgOrderLabel.setText(String.format("%.2f руб.", avgOrder));

        // В реальном приложении здесь был бы запрос к базе данных
        detailLastOrderLabel.setText("Недоступно");

        detailNotesArea.setText(client.getNotes() != null ? client.getNotes() : "");
    }

    private String getClientTypeDisplay(String type) {
        switch (type) {
            case "REGULAR": return "Постоянный клиент ⭐";
            case "NEW": return "Новый клиент";
            case "CORPORATE": return "Юридическое лицо";
            default: return type;
        }
    }

    private void loadOrderHistory(int clientId) {
        // В реальном приложении здесь загружалась бы история заказов
        // orderHistoryTable.getItems().clear();
        // orderHistoryTable.getItems().addAll(...);
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        String clientType = typeFilter.getValue();

        clientsList.clear();
        clientsList.addAll(clientDAO.searchClients(searchTerm, clientType));

        // Сортировка
        String sortBy = sortCombo.getValue();
        if ("По количеству заказов".equals(sortBy)) {
            clientsList.sort((c1, c2) -> Integer.compare(c2.getTotalOrders(), c1.getTotalOrders()));
        } else if ("По сумме заказов".equals(sortBy)) {
            clientsList.sort((c1, c2) -> Double.compare(c2.getTotalSpent(), c1.getTotalSpent()));
        } else if ("По алфавиту".equals(sortBy)) {
            clientsList.sort((c1, c2) -> c1.getFullName().compareToIgnoreCase(c2.getFullName()));
        }
        // По дате регистрации - уже отсортировано в DAO
    }

    @FXML
    private void handleAddClient() {
        showClientDetails(null);
    }

    @FXML
    private void handleEditClient() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showClientDetails(selected);
        } else {
            showAlert("Выберите клиента для редактирования");
        }
    }

    @FXML
    private void handleExport() {
        // Экспорт в CSV или Excel
        System.out.println("Экспорт клиентов...");
    }

    @FXML
    private void handleCall() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            System.out.println("Звонок клиенту: " + selected.getPhone());
        }
    }

    @FXML
    private void handleEmail() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected != null && selected.getEmail() != null) {
            System.out.println("Письмо клиенту: " + selected.getEmail());
        }
    }

    @FXML
    private void handleNewOrder() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            System.out.println("Новый заказ для клиента: " + selected.getFullName());
        }
    }

    @FXML
    private void handleSendDiscount() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            System.out.println("Отправка скидки клиенту: " + selected.getFullName());
        }
    }

    private void showDeviceDialog(Client client) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/repairshop/view/device_dialog.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Добавить устройство");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(clientsTable.getScene().getWindow());

            Scene scene = new Scene(loader.load());
            dialogStage.setScene(scene);

            DeviceDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            // Создаем новое устройство и устанавливаем клиента
            Device newDevice = new Device();
            newDevice.setClientId(client.getId());
            controller.setDevice(newDevice);

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                Device createdDevice = controller.getDevice();
                if (deviceDAO.createDevice(createdDevice)) {
                    showAlert("Устройство успешно добавлено");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка при открытии диалога: " + e.getMessage());
        }
    }


    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}