package repairshop.controller.dialogs;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import repairshop.dao.ClientDAO;
import repairshop.dao.DeviceDAO;
import repairshop.model.Client;
import repairshop.model.Device;
import repairshop.util.Validator;

import java.time.LocalDate;

public class DeviceDialogController {

    @FXML private ComboBox<Client> clientCombo;
    @FXML private TextField brandField;
    @FXML private TextField modelField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField serialField;
    @FXML private TextArea specificationsArea;
    @FXML private DatePicker purchaseDatePicker;
    @FXML private DatePicker warrantyDatePicker;
    @FXML private ComboBox<String> conditionCombo;
    @FXML private TextArea notesArea;

    @FXML private Label clientErrorLabel;
    @FXML private Label brandErrorLabel;
    @FXML private Label modelErrorLabel;
    @FXML private Label typeErrorLabel;
    @FXML private Label serialErrorLabel;
    @FXML private Label warrantyErrorLabel;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private Stage dialogStage;
    private Device device;
    private boolean okClicked = false;
    private DeviceDAO deviceDAO = new DeviceDAO();
    private ClientDAO clientDAO = new ClientDAO();

    @FXML
    private void initialize() {
        // Загружаем данные
        loadClients();
        loadDeviceTypes();
        loadConditions();

        // Устанавливаем валидаторы
        setupValidators();

        // Настройка обработчиков
        saveButton.setOnAction(e -> handleSave());
        cancelButton.setOnAction(e -> handleCancel());

        // Настройка DatePickers
        purchaseDatePicker.setValue(LocalDate.now());
        warrantyDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (purchaseDatePicker.getValue() != null &&
                        date.isBefore(purchaseDatePicker.getValue())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #ffc0cb;");
                }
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

    private void loadDeviceTypes() {
        typeCombo.getItems().addAll("SMARTPHONE", "TABLET", "LAPTOP",
                "DESKTOP", "MONITOR", "PRINTER", "OTHER");
        typeCombo.getItems().addAll(deviceDAO.getAllDeviceTypes());
    }

    private void loadConditions() {
        conditionCombo.getItems().addAll("NEW", "GOOD", "FAIR", "POOR", "BROKEN");
        conditionCombo.getItems().addAll(deviceDAO.getAllConditions());
        conditionCombo.setValue("GOOD");
    }

    private void setupValidators() {
        // Валидация при изменении текста
        brandField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateBrand();
        });

        modelField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateModel();
        });

        serialField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateSerial();
        });

        warrantyDatePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateWarrantyDate();
        });

        typeCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateType();
        });

        clientCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateClient();
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setDevice(Device device) {
        this.device = device;

        if (device != null) {
            // Заполняем поля данными
            clientCombo.setValue(findClientById(device.getClientId()));
            brandField.setText(device.getBrand());
            modelField.setText(device.getModel());
            typeCombo.setValue(device.getDeviceType());
            serialField.setText(device.getSerialNumber());
            specificationsArea.setText(device.getSpecifications());
            purchaseDatePicker.setValue(device.getPurchaseDate());
            warrantyDatePicker.setValue(device.getWarrantyUntil());
            conditionCombo.setValue(device.getCondition());
            notesArea.setText(device.getNotes());
        }
    }

    private Client findClientById(int clientId) {
        return clientCombo.getItems().stream()
                .filter(client -> client.getId() == clientId)
                .findFirst()
                .orElse(null);
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    public Device getDevice() {
        return device;
    }

    @FXML
    private void handleSave() {
        if (validateAll()) {
            if (device == null) {
                device = new Device();
            }

            device.setClientId(clientCombo.getValue().getId());
            device.setBrand(brandField.getText().trim());
            device.setModel(modelField.getText().trim());
            device.setDeviceType(typeCombo.getValue());
            device.setSerialNumber(serialField.getText().trim());
            device.setSpecifications(specificationsArea.getText().trim());
            device.setPurchaseDate(purchaseDatePicker.getValue());
            device.setWarrantyUntil(warrantyDatePicker.getValue());
            device.setCondition(conditionCombo.getValue());
            device.setNotes(notesArea.getText().trim());

            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    // Методы валидации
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

    private boolean validateBrand() {
        boolean isValid = Validator.validateNotEmpty(brandField.getText()) &&
                Validator.validateLength(brandField.getText(), 1, 50);

        if (!isValid) {
            brandErrorLabel.setText("Бренд обязателен (1-50 символов)");
            brandErrorLabel.setTextFill(Color.RED);
        } else {
            brandErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateModel() {
        boolean isValid = Validator.validateNotEmpty(modelField.getText()) &&
                Validator.validateLength(modelField.getText(), 1, 50);

        if (!isValid) {
            modelErrorLabel.setText("Модель обязательна (1-50 символов)");
            modelErrorLabel.setTextFill(Color.RED);
        } else {
            modelErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateType() {
        boolean isValid = typeCombo.getValue() != null &&
                !typeCombo.getValue().isEmpty();

        if (!isValid) {
            typeErrorLabel.setText("Выберите тип устройства");
            typeErrorLabel.setTextFill(Color.RED);
        } else {
            typeErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateSerial() {
        boolean isValid = Validator.validateSerialNumber(serialField.getText());

        if (!isValid) {
            serialErrorLabel.setText("Серийный номер может содержать только буквы, цифры и дефисы");
            serialErrorLabel.setTextFill(Color.RED);
        } else if (device == null ||
                (device.getId() == 0 && deviceDAO.deviceExists(serialField.getText().trim()))) {
            isValid = false;
            serialErrorLabel.setText("Устройство с таким серийным номером уже существует");
            serialErrorLabel.setTextFill(Color.RED);
        } else {
            serialErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateWarrantyDate() {
        boolean isValid = true;

        if (warrantyDatePicker.getValue() != null &&
                purchaseDatePicker.getValue() != null &&
                warrantyDatePicker.getValue().isBefore(purchaseDatePicker.getValue())) {
            isValid = false;
            warrantyErrorLabel.setText("Дата окончания гарантии не может быть раньше даты покупки");
            warrantyErrorLabel.setTextFill(Color.RED);
        } else {
            warrantyErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateAll() {
        boolean clientValid = validateClient();
        boolean brandValid = validateBrand();
        boolean modelValid = validateModel();
        boolean typeValid = validateType();
        boolean serialValid = validateSerial();
        boolean warrantyValid = validateWarrantyDate();

        return clientValid && brandValid && modelValid &&
                typeValid && serialValid && warrantyValid;
    }
}