package repairshop.controller.dialogs;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import repairshop.dao.ClientDAO;
import repairshop.model.Client;

public class ClientDialogController {

    @FXML private Label headerLabel;
    @FXML private TextField fullNameField;
    @FXML private TextField phoneField;
    @FXML private Button checkPhoneBtn;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextField addressField;

    @FXML private VBox corporateSection;
    @FXML private TextField companyField;
    @FXML private TextField contactPersonField;
    @FXML private TextField innField;

    @FXML private ComboBox<String> discountTypeCombo;
    @FXML private TextField discountValueField;
    @FXML private Label discountUnitLabel;

    @FXML private ComboBox<String> contactMethodCombo;
    @FXML private ComboBox<String> sourceCombo;
    @FXML private TextArea notesArea;

    @FXML private VBox historySection;
    @FXML private Label totalOrdersLabel;
    @FXML private Label totalSpentLabel;
    @FXML private Label avgOrderLabel;
    @FXML private Label regDateLabel;

    private ClientDAO clientDAO = new ClientDAO();
    private Client client;

    @FXML
    private void initialize() {
        setupComboBoxes();
        setupListeners();
    }

    private void setupComboBoxes() {
        // Тип клиента
        typeCombo.getItems().addAll("NEW", "REGULAR", "CORPORATE", "VIP");
        typeCombo.setValue("NEW");

        // Тип скидки
        discountTypeCombo.getItems().addAll("NONE", "PERCENTAGE", "FIXED");
        discountTypeCombo.setValue("NONE");

        // Способ связи
        contactMethodCombo.getItems().addAll("PHONE", "EMAIL", "WHATSAPP", "TELEGRAM");
        contactMethodCombo.setValue("PHONE");

        // Источник
        sourceCombo.getItems().addAll("WALK_IN", "RECOMMENDATION", "WEBSITE",
                "SOCIAL_MEDIA", "ADVERTISEMENT");
        sourceCombo.setValue("WALK_IN");
    }

    private void setupListeners() {
        // Показать/скрыть секцию для юр. лиц
        typeCombo.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    boolean isCorporate = "CORPORATE".equals(newValue);
                    corporateSection.setVisible(isCorporate);
                    corporateSection.setManaged(isCorporate);
                }
        );

        // Обновление единиц измерения скидки
        discountTypeCombo.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    switch (newValue) {
                        case "PERCENTAGE":
                            discountUnitLabel.setText("%");
                            break;
                        case "FIXED":
                            discountUnitLabel.setText("руб.");
                            break;
                        default:
                            discountUnitLabel.setText("");
                    }
                }
        );

        // Валидация телефона
        phoneField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("[+0-9\\-()\\s]*")) {
                phoneField.setText(oldValue);
            }
        });

        // Валидация ИНН
        innField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                innField.setText(oldValue);
            }
        });

        // Валидация скидки
        discountValueField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*(\\.\\d*)?")) {
                discountValueField.setText(oldValue);
            }
        });
    }

    public void setClient(Client client) {
        this.client = client;
        if (client != null) {
            headerLabel.setText("Редактирование клиента");
            loadClientData();
            showHistorySection();
        } else {
            headerLabel.setText("Новый клиент");
        }
    }

    private void loadClientData() {
        if (client == null) return;

        fullNameField.setText(client.getFullName());
        phoneField.setText(client.getPhone());
        emailField.setText(client.getEmail());
        typeCombo.setValue(client.getClientType());
        addressField.setText(client.getAddress());

        if (client.getCompanyName() != null) {
            companyField.setText(client.getCompanyName());
        }

        if (client.getContactPerson() != null) {
            contactPersonField.setText(client.getContactPerson());
        }

        if (client.getTaxNumber() != null) {
            innField.setText(client.getTaxNumber());
        }

        if (client.getDiscountType() != null) {
            discountTypeCombo.setValue(client.getDiscountType());
        }

        if (client.getDiscountPercent() > 0) {
            discountValueField.setText(String.valueOf(client.getDiscountPercent()));
        }

        if (client.getPreferredContact() != null) {
            contactMethodCombo.setValue(client.getPreferredContact());
        }

        if (client.getSource() != null) {
            sourceCombo.setValue(client.getSource());
        }

        if (client.getNotes() != null) {
            notesArea.setText(client.getNotes());
        }
    }

    private void showHistorySection() {
        historySection.setVisible(true);
        historySection.setManaged(true);

        totalOrdersLabel.setText(String.valueOf(client.getTotalOrders()));
        totalSpentLabel.setText(String.format("%.2f руб.", client.getTotalSpent()));
        avgOrderLabel.setText(String.format("%.2f руб.", client.getAverageOrderValue()));
        regDateLabel.setText(client.getRegistrationDate().toString());
    }

    @FXML
    private void handleCheckPhone() {
        String phone = phoneField.getText().trim();
        if (phone.isEmpty()) {
            showAlert("Введите номер телефона", Alert.AlertType.WARNING);
            return;
        }

        Client existingClient = clientDAO.getClientByPhone(phone);
        if (existingClient != null) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Клиент найден");
            alert.setHeaderText("Клиент с таким номером уже существует:");
            alert.setContentText(
                    String.format("ФИО: %s\nЗаказов: %d\nПотрачено: %.2f руб.",
                            existingClient.getFullName(),
                            existingClient.getTotalOrders(),
                            existingClient.getTotalSpent())
            );
            alert.showAndWait();
        } else {
            showAlert("Клиент с таким номером не найден", Alert.AlertType.INFORMATION);
        }
    }

    public Client getClient() {
        if (client == null) {
            client = new Client();
        }

        client.setFullName(fullNameField.getText());
        client.setPhone(phoneField.getText());
        client.setEmail(emailField.getText());
        client.setClientType(typeCombo.getValue());
        client.setAddress(addressField.getText());

        if ("CORPORATE".equals(typeCombo.getValue())) {
            client.setCompanyName(companyField.getText());
            client.setContactPerson(contactPersonField.getText());
            client.setTaxNumber(innField.getText());
        }

        client.setDiscountType(discountTypeCombo.getValue());
        if (!discountValueField.getText().isEmpty()) {
            try {
                client.setDiscountPercent(Double.parseDouble(discountValueField.getText()));
            } catch (NumberFormatException e) {
                client.setDiscountPercent(0);
            }
        }

        client.setPreferredContact(contactMethodCombo.getValue());
        client.setSource(sourceCombo.getValue());
        client.setNotes(notesArea.getText());

        return client;
    }

    public boolean validate() {
        StringBuilder errors = new StringBuilder();

        if (fullNameField.getText().isEmpty()) {
            errors.append("• Введите ФИО клиента\n");
        }

        if (phoneField.getText().isEmpty()) {
            errors.append("• Введите номер телефона\n");
        } else if (!isValidPhone(phoneField.getText())) {
            errors.append("• Введите корректный номер телефона\n");
        }

        if (emailField.getText() != null && !emailField.getText().isEmpty() &&
                !isValidEmail(emailField.getText())) {
            errors.append("• Введите корректный email\n");
        }

        if ("CORPORATE".equals(typeCombo.getValue())) {
            if (companyField.getText().isEmpty()) {
                errors.append("• Введите название компании\n");
            }
            if (innField.getText().isEmpty()) {
                errors.append("• Введите ИНН\n");
            } else if (innField.getText().length() != 10 && innField.getText().length() != 12) {
                errors.append("• ИНН должен содержать 10 или 12 цифр\n");
            }
        }

        if (errors.length() > 0) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка валидации");
            alert.setHeaderText("Пожалуйста, исправьте следующие ошибки:");
            alert.setContentText(errors.toString());
            alert.showAndWait();
            return false;
        }

        return true;
    }

    private boolean isValidPhone(String phone) {
        // Простая валидация телефона
        String cleanPhone = phone.replaceAll("[^0-9]", "");
        return cleanPhone.length() >= 10;
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}