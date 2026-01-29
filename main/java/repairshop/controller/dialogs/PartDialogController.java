package repairshop.controller.dialogs;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import repairshop.dao.SparePartDAO;
import repairshop.model.SparePart;
import repairshop.util.Validator;

public class PartDialogController {

    @FXML private TextField nameField;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private TextField manufacturerField;
    @FXML private TextField partNumberField;
    @FXML private TextField quantityField;
    @FXML private TextField minQuantityField;
    @FXML private TextField purchasePriceField;
    @FXML private TextField salePriceField;
    @FXML private TextField supplierField;
    @FXML private TextField locationField;
    @FXML private TextArea descriptionArea;

    @FXML private Label nameErrorLabel;
    @FXML private Label categoryErrorLabel;
    @FXML private Label quantityErrorLabel;
    @FXML private Label minQuantityErrorLabel;
    @FXML private Label purchasePriceErrorLabel;
    @FXML private Label salePriceErrorLabel;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private Stage dialogStage;
    private SparePart part;
    private boolean okClicked = false;
    private SparePartDAO partDAO = new SparePartDAO();

    @FXML
    private void initialize() {
        // Загружаем категории
        categoryCombo.getItems().addAll(partDAO.getAllCategories());

        // Устанавливаем валидаторы
        setupValidators();

        // Настройка обработчиков
        saveButton.setOnAction(e -> handleSave());
        cancelButton.setOnAction(e -> handleCancel());
    }

    private void setupValidators() {
        // Валидация при изменении текста
        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateName();
        });

        quantityField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateQuantity();
        });

        minQuantityField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateMinQuantity();
        });

        purchasePriceField.textProperty().addListener((observable, oldValue, newValue) -> {
            validatePurchasePrice();
        });

        salePriceField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateSalePrice();
        });

        categoryCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateCategory();
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setPart(SparePart part) {
        this.part = part;

        if (part != null) {
            // Заполняем поля данными
            nameField.setText(part.getName());
            categoryCombo.setValue(part.getCategory());
            manufacturerField.setText(part.getManufacturer());
            partNumberField.setText(part.getPartNumber());
            quantityField.setText(String.valueOf(part.getQuantity()));
            minQuantityField.setText(String.valueOf(part.getMinQuantity()));
            purchasePriceField.setText(String.valueOf(part.getPurchasePrice()));
            salePriceField.setText(String.valueOf(part.getSalePrice()));
            supplierField.setText(part.getSupplier());
            locationField.setText(part.getLocation());
            descriptionArea.setText(part.getDescription());
        }
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    public SparePart getPart() {
        return part;
    }

    @FXML
    private void handleSave() {
        if (validateAll()) {
            if (part == null) {
                part = new SparePart();
            }

            part.setName(nameField.getText().trim());
            part.setCategory(categoryCombo.getValue());
            part.setManufacturer(manufacturerField.getText().trim());
            part.setPartNumber(partNumberField.getText().trim());
            part.setQuantity(Integer.parseInt(quantityField.getText().trim()));
            part.setMinQuantity(Integer.parseInt(minQuantityField.getText().trim()));
            part.setPurchasePrice(Double.parseDouble(purchasePriceField.getText().trim()));
            part.setSalePrice(Double.parseDouble(salePriceField.getText().trim()));
            part.setSupplier(supplierField.getText().trim());
            part.setLocation(locationField.getText().trim());
            part.setDescription(descriptionArea.getText().trim());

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
        boolean isValid = Validator.validateNotEmpty(nameField.getText()) &&
                Validator.validateLength(nameField.getText(), 2, 100);

        if (!isValid) {
            nameErrorLabel.setText("Название обязательно (2-100 символов)");
            nameErrorLabel.setTextFill(Color.RED);
        } else {
            nameErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateCategory() {
        boolean isValid = categoryCombo.getValue() != null &&
                !categoryCombo.getValue().isEmpty();

        if (!isValid) {
            categoryErrorLabel.setText("Выберите категорию");
            categoryErrorLabel.setTextFill(Color.RED);
        } else {
            categoryErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateQuantity() {
        boolean isValid = Validator.validateQuantity(quantityField.getText());

        if (!isValid) {
            quantityErrorLabel.setText("Количество должно быть целым числом ≥ 0");
            quantityErrorLabel.setTextFill(Color.RED);
        } else {
            quantityErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateMinQuantity() {
        boolean isValid = Validator.validateQuantity(minQuantityField.getText());

        if (isValid) {
            try {
                int minQuantity = Integer.parseInt(minQuantityField.getText().trim());
                int quantity = Integer.parseInt(quantityField.getText().trim());
                if (minQuantity > quantity) {
                    isValid = false;
                    quantityErrorLabel.setText("Мин. количество не может быть больше текущего");
                    quantityErrorLabel.setTextFill(Color.RED);
                }
            } catch (NumberFormatException e) {
                isValid = false;
            }
        }

        if (!isValid && quantityErrorLabel.getText().isEmpty()) {
            minQuantityErrorLabel.setText("Мин. количество должно быть целым числом ≥ 0");
            minQuantityErrorLabel.setTextFill(Color.RED);
        } else {
            minQuantityErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validatePurchasePrice() {
        boolean isValid = Validator.validatePrice(purchasePriceField.getText());

        if (!isValid) {
            purchasePriceErrorLabel.setText("Цена закупки должна быть положительным числом");
            purchasePriceErrorLabel.setTextFill(Color.RED);
        } else {
            purchasePriceErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateSalePrice() {
        boolean isValid = Validator.validatePrice(salePriceField.getText());

        if (isValid && !purchasePriceField.getText().isEmpty()) {
            try {
                double purchasePrice = Double.parseDouble(purchasePriceField.getText().trim());
                double salePrice = Double.parseDouble(salePriceField.getText().trim());
                if (salePrice < purchasePrice) {
                    isValid = false;
                    salePriceErrorLabel.setText("Цена продажи не может быть ниже цены закупки");
                    salePriceErrorLabel.setTextFill(Color.RED);
                }
            } catch (NumberFormatException e) {
                isValid = false;
            }
        }

        if (!isValid && salePriceErrorLabel.getText().isEmpty()) {
            salePriceErrorLabel.setText("Цена продажи должна быть положительным числом");
            salePriceErrorLabel.setTextFill(Color.RED);
        } else {
            salePriceErrorLabel.setText("");
        }

        return isValid;
    }

    private boolean validateAll() {
        boolean nameValid = validateName();
        boolean categoryValid = validateCategory();
        boolean quantityValid = validateQuantity();
        boolean minQuantityValid = validateMinQuantity();
        boolean purchasePriceValid = validatePurchasePrice();
        boolean salePriceValid = validateSalePrice();

        return nameValid && categoryValid && quantityValid &&
                minQuantityValid && purchasePriceValid && salePriceValid;
    }
}