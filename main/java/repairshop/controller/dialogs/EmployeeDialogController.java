package repairshop.controller.dialogs;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import repairshop.dao.EmployeeDAO;
import repairshop.model.Employee;
import repairshop.util.Validator;

public class EmployeeDialogController {

    @FXML private TextField fullNameField;
    @FXML private ComboBox<String> positionCombo;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField hourlyRateField;
    @FXML private TextField specializationField;
    @FXML private TextField addressField;
    @FXML private TextField passportField;
    @FXML private TextField innField;
    @FXML private TextField bankAccountField;
    @FXML private TextArea notesArea;

    @FXML private Label nameErrorLabel;
    @FXML private Label positionErrorLabel;
    @FXML private Label phoneErrorLabel;
    @FXML private Label emailErrorLabel;
    @FXML private Label hourlyRateErrorLabel;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private Stage dialogStage;
    private Employee employee;
    private boolean okClicked = false;
    private EmployeeDAO employeeDAO = new EmployeeDAO();

    @FXML
    private void initialize() {
        // Загружаем должности
        positionCombo.getItems().addAll(employeeDAO.getAllPositions());

        // Устанавливаем валидаторы
        setupValidators();

        // Настройка обработчиков
        saveButton.setOnAction(e -> handleSave());
        cancelButton.setOnAction(e -> handleCancel());
    }

    private void setupValidators() {
        // Валидация при изменении текста
        fullNameField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateName();
        });

        phoneField.textProperty().addListener((observable, oldValue, newValue) -> {
            validatePhone();
        });

        emailField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateEmail();
        });

        hourlyRateField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateHourlyRate();
        });

        positionCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            validatePosition();
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;

        if (employee != null) {
            // Заполняем поля данными
            fullNameField.setText(employee.getFullName());
            positionCombo.setValue(employee.getPosition());
            phoneField.setText(employee.getPhone());
            emailField.setText(employee.getEmail());
            hourlyRateField.setText(String.valueOf(employee.getHourlyRate()));
            specializationField.setText(employee.getSpecialization());
            addressField.setText(employee.getAddress());
            passportField.setText(employee.getPassport());
            innField.setText(employee.getInn());
            bankAccountField.setText(employee.getBankAccount());
            notesArea.setText(employee.getNotes());
        }
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    public Employee getEmployee() {
        return employee;
    }

    @FXML
    private void handleSave() {
        if (validateAll()) {
            if (employee == null) {
                employee = new Employee();
            }

            employee.setFullName(fullNameField.getText().trim());
            employee.setPosition(positionCombo.getValue());
            employee.setPhone(phoneField.getText().trim());
            employee.setEmail(emailField.getText().trim());
            employee.setHourlyRate(Double.parseDouble(hourlyRateField.getText().trim()));
            employee.setSpecialization(specializationField.getText().trim());
            employee.setAddress(addressField.getText().trim());
            employee.setPassport(passportField.getText().trim());
            employee.setInn(innField.getText().trim());
            employee.setBankAccount(bankAccountField.getText().trim());
            employee.setNotes(notesArea.getText().trim());

            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    // Методы валидации
    private boolean validateName() {
        boolean isValid = Validator.validateNotEmpty(fullNameField.getText()) &&
                Validator.validateLength(fullNameField.getText(), 2, 100);

        if (!isValid) {
            nameErrorLabel.setText("ФИО обязательно (2-100 символов)");
            nameErrorLabel.setTextFill(Color.RED);
        } else {
            nameErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validatePosition() {
        boolean isValid = positionCombo.getValue() != null &&
                !positionCombo.getValue().isEmpty();

        if (!isValid) {
            positionErrorLabel.setText("Выберите должность");
            positionErrorLabel.setTextFill(Color.RED);
        } else {
            positionErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validatePhone() {
        boolean isValid = Validator.validatePhone(phoneField.getText());

        if (!isValid) {
            phoneErrorLabel.setText(Validator.getPhoneError());
            phoneErrorLabel.setTextFill(Color.RED);
        } else {
            phoneErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateEmail() {
        boolean isValid = Validator.validateEmail(emailField.getText());

        if (!isValid) {
            emailErrorLabel.setText(Validator.getEmailError());
            emailErrorLabel.setTextFill(Color.RED);
        } else {
            emailErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateHourlyRate() {
        boolean isValid = Validator.validateHourlyRate(hourlyRateField.getText());

        if (!isValid) {
            hourlyRateErrorLabel.setText("Ставка должна быть от 0 до 10000 руб./час");
            hourlyRateErrorLabel.setTextFill(Color.RED);
        } else {
            hourlyRateErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateAll() {
        boolean nameValid = validateName();
        boolean positionValid = validatePosition();
        boolean phoneValid = validatePhone();
        boolean emailValid = validateEmail();
        boolean hourlyRateValid = validateHourlyRate();

        return nameValid && positionValid && phoneValid && emailValid && hourlyRateValid;
    }
}