package repairshop.controller.dialogs;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import repairshop.dao.ClientDAO;
import repairshop.dao.DeviceDAO;
import repairshop.dao.EmployeeDAO;
import repairshop.dao.OrderDAO;
import repairshop.model.Client;
import repairshop.model.Device;
import repairshop.model.Employee;
import repairshop.model.Order;
import repairshop.util.Validator;

import java.time.LocalDate;

public class OrderDialogController {

    @FXML private TextField orderNumberField;
    @FXML private ComboBox<Client> clientCombo;
    @FXML private ComboBox<Device> deviceCombo;
    @FXML private ComboBox<Employee> technicianCombo;
    @FXML private TextArea problemArea;
    @FXML private TextArea diagnosisArea;
    @FXML private DatePicker estimatedDatePicker;
    @FXML private ComboBox<String> statusCombo;
    @FXML private TextField totalCostField;
    @FXML private TextArea notesArea;

    @FXML private Label clientErrorLabel;
    @FXML private Label deviceErrorLabel;
    @FXML private Label problemErrorLabel;
    @FXML private Label orderNumberErrorLabel;
    @FXML private Label statusErrorLabel;
    @FXML private Label costErrorLabel;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private Stage dialogStage;
    private Order order;
    private boolean okClicked = false;
    private OrderDAO orderDAO = new OrderDAO();
    private ClientDAO clientDAO = new ClientDAO();
    private DeviceDAO deviceDAO = new DeviceDAO();
    private EmployeeDAO employeeDAO = new EmployeeDAO();

    @FXML
    private void initialize() {
        // Загружаем данные
        loadClients();
        loadTechnicians();
        loadStatuses();

        // Генерируем номер заказа
        orderNumberField.setText(orderDAO.generateOrderNumber());

        // Устанавливаем валидаторы
        setupValidators();

        // Настройка обработчиков
        saveButton.setOnAction(e -> handleSave());
        cancelButton.setOnAction(e -> handleCancel());

        // Настройка DatePicker
        estimatedDatePicker.setValue(LocalDate.now().plusDays(3));

        // При выборе клиента загружаем его устройства
        clientCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                loadClientDevices(newValue.getId());
            }
        });
    }

    private void loadClients() {
        clientCombo.getItems().addAll(clientDAO.getAllClients());
        clientCombo.setCellFactory(lv -> new ListCell<Client>() {
            @Override
            protected void updateItem(Client client, boolean empty) {
                super.updateItem(client, empty);
                setText(empty ? "" : client.getFullName() + " (" + client.getPhone() + ")");
            }
        });
        clientCombo.setButtonCell(new ListCell<Client>() {
            @Override
            protected void updateItem(Client client, boolean empty) {
                super.updateItem(client, empty);
                setText(empty ? "" : client.getFullName() + " (" + client.getPhone() + ")");
            }
        });
    }

    private void loadClientDevices(int clientId) {
        deviceCombo.getItems().clear();
        deviceCombo.getItems().addAll(deviceDAO.getDevicesByClient(clientId));
        deviceCombo.setCellFactory(lv -> new ListCell<Device>() {
            @Override
            protected void updateItem(Device device, boolean empty) {
                super.updateItem(device, empty);
                setText(empty ? "" : device.getBrand() + " " + device.getModel() +
                        (device.getSerialNumber() != null ? " (" + device.getSerialNumber() + ")" : ""));
            }
        });
        deviceCombo.setButtonCell(new ListCell<Device>() {
            @Override
            protected void updateItem(Device device, boolean empty) {
                super.updateItem(device, empty);
                setText(empty ? "" : device.getBrand() + " " + device.getModel() +
                        (device.getSerialNumber() != null ? " (" + device.getSerialNumber() + ")" : ""));
            }
        });
    }

    private void loadTechnicians() {
        technicianCombo.getItems().addAll(employeeDAO.getTechnicians());
        technicianCombo.setCellFactory(lv -> new ListCell<Employee>() {
            @Override
            protected void updateItem(Employee employee, boolean empty) {
                super.updateItem(employee, empty);
                setText(empty ? "" : employee.getFullName() + " (" + employee.getPosition() + ")");
            }
        });
        technicianCombo.setButtonCell(new ListCell<Employee>() {
            @Override
            protected void updateItem(Employee employee, boolean empty) {
                super.updateItem(employee, empty);
                setText(empty ? "" : employee.getFullName() + " (" + employee.getPosition() + ")");
            }
        });
    }

    private void loadStatuses() {
        statusCombo.getItems().addAll(
                "NEW", "DIAGNOSIS", "WAITING_PARTS", "IN_PROGRESS",
                "TESTING", "READY", "COMPLETED", "CANCELLED"
        );
        statusCombo.setValue("NEW");
    }

    private void setupValidators() {
        // Валидация при изменении текста
        orderNumberField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateOrderNumber();
        });

        problemArea.textProperty().addListener((observable, oldValue, newValue) -> {
            validateProblem();
        });

        totalCostField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateCost();
        });

        clientCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateClient();
        });

        deviceCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateDevice();
        });

        statusCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateStatus();
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setOrder(Order order) {
        this.order = order;

        if (order != null) {
            // Заполняем поля данными
            orderNumberField.setText(order.getOrderNumber());

            // Находим и устанавливаем клиента
            Client client = findClientById(order.getClientId());
            if (client != null) {
                clientCombo.setValue(client);
                loadClientDevices(client.getId());

                // Находим и устанавливаем устройство
                Device device = findDeviceById(order.getDeviceId());
                if (device != null) {
                    deviceCombo.setValue(device);
                }
            }

            // Находим и устанавливаем техника
            if (order.getTechnicianId() > 0) {
                Employee technician = findEmployeeById(order.getTechnicianId());
                if (technician != null) {
                    technicianCombo.setValue(technician);
                }
            }

            problemArea.setText(order.getProblemDescription());
            diagnosisArea.setText(order.getDiagnosis());
            estimatedDatePicker.setValue(order.getEstimatedCompletionDate());
            statusCombo.setValue(order.getStatus());
            totalCostField.setText(String.valueOf(order.getTotalCost()));
            notesArea.setText(order.getNotes());
        }
    }

    private Client findClientById(int clientId) {
        return clientCombo.getItems().stream()
                .filter(client -> client.getId() == clientId)
                .findFirst()
                .orElse(null);
    }

    private Device findDeviceById(int deviceId) {
        return deviceCombo.getItems().stream()
                .filter(device -> device.getId() == deviceId)
                .findFirst()
                .orElse(null);
    }

    private Employee findEmployeeById(int employeeId) {
        return technicianCombo.getItems().stream()
                .filter(employee -> employee.getId() == employeeId)
                .findFirst()
                .orElse(null);
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    public Order getOrder() {
        return order;
    }

    @FXML
    private void handleSave() {
        if (validateAll()) {
            if (order == null) {
                order = new Order();
            }

            order.setOrderNumber(orderNumberField.getText().trim());
            order.setClientId(clientCombo.getValue().getId());
            order.setDeviceId(deviceCombo.getValue().getId());

            if (technicianCombo.getValue() != null) {
                order.setTechnicianId(technicianCombo.getValue().getId());
            }

            // Для демонстрации - текущий пользователь как приемщик
            order.setReceptionistId(1);

            order.setProblemDescription(problemArea.getText().trim());
            order.setDiagnosis(diagnosisArea.getText().trim());
            order.setEstimatedCompletionDate(estimatedDatePicker.getValue());
            order.setStatus(statusCombo.getValue());

            try {
                order.setTotalCost(Double.parseDouble(totalCostField.getText().trim()));
            } catch (NumberFormatException e) {
                order.setTotalCost(0);
            }

            order.setNotes(notesArea.getText().trim());

            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    // Методы валидации
    private boolean validateOrderNumber() {
        boolean isValid = Validator.validateNotEmpty(orderNumberField.getText());

        if (!isValid) {
            orderNumberErrorLabel.setText("Номер заказа обязателен");
            orderNumberErrorLabel.setTextFill(Color.RED);
        } else {
            orderNumberErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateClient() {
        boolean isValid = clientCombo.getValue() != null;

        if (!isValid) {
            clientErrorLabel.setText("Выберите клиента");
            clientErrorLabel.setTextFill(Color.RED);
        } else {
            clientErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateDevice() {
        boolean isValid = deviceCombo.getValue() != null;

        if (!isValid) {
            deviceErrorLabel.setText("Выберите устройство");
            deviceErrorLabel.setTextFill(Color.RED);
        } else {
            deviceErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateProblem() {
        boolean isValid = Validator.validateNotEmpty(problemArea.getText()) &&
                Validator.validateLength(problemArea.getText(), 10, 1000);

        if (!isValid) {
            problemErrorLabel.setText("Описание проблемы обязательно (10-1000 символов)");
            problemErrorLabel.setTextFill(Color.RED);
        } else {
            problemErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateStatus() {
        boolean isValid = statusCombo.getValue() != null &&
                !statusCombo.getValue().isEmpty();

        if (!isValid) {
            statusErrorLabel.setText("Выберите статус");
            statusErrorLabel.setTextFill(Color.RED);
        } else {
            statusErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateCost() {
        boolean isValid = Validator.validatePrice(totalCostField.getText());

        if (!isValid) {
            costErrorLabel.setText("Стоимость должна быть положительным числом");
            costErrorLabel.setTextFill(Color.RED);
        } else {
            costErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateAll() {
        boolean orderNumberValid = validateOrderNumber();
        boolean clientValid = validateClient();
        boolean deviceValid = validateDevice();
        boolean problemValid = validateProblem();
        boolean statusValid = validateStatus();
        boolean costValid = validateCost();

        return orderNumberValid && clientValid && deviceValid &&
                problemValid && statusValid && costValid;
    }
}