package repairshop.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import repairshop.controller.dialogs.PartDialogController;
import repairshop.dao.SparePartDAO;
import repairshop.model.SparePart;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;

public class PartsController implements Initializable {

    @FXML private TableView<SparePart> partsTable;
    @FXML private TableColumn<SparePart, Integer> idColumn;
    @FXML private TableColumn<SparePart, String> nameColumn;
    @FXML private TableColumn<SparePart, String> categoryColumn;
    @FXML private TableColumn<SparePart, String> manufacturerColumn;
    @FXML private TableColumn<SparePart, Integer> quantityColumn;
    @FXML private TableColumn<SparePart, Integer> minColumn;
    @FXML private TableColumn<SparePart, Double> purchaseColumn;
    @FXML private TableColumn<SparePart, Double> saleColumn;
    @FXML private TableColumn<SparePart, String> supplierColumn;
    @FXML private TableColumn<SparePart, String> locationColumn;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private CheckBox lowStockCheck;

    @FXML private Label totalPartsLabel;
    @FXML private Label lowStockLabel;
    @FXML private Label totalValueLabel;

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

    private ObservableList<SparePart> partsList = FXCollections.observableArrayList();
    private SparePartDAO partDAO = new SparePartDAO();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupFilters();
        loadParts();
        setupStatistics();
        setupTableSelectionListener();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        nameColumn.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        categoryColumn.setCellValueFactory(cellData -> cellData.getValue().categoryProperty());
        manufacturerColumn.setCellValueFactory(cellData -> cellData.getValue().manufacturerProperty());
        quantityColumn.setCellValueFactory(cellData -> cellData.getValue().quantityProperty().asObject());
        minColumn.setCellValueFactory(cellData -> cellData.getValue().minQuantityProperty().asObject());
        purchaseColumn.setCellValueFactory(cellData -> cellData.getValue().purchasePriceProperty().asObject());
        saleColumn.setCellValueFactory(cellData -> cellData.getValue().salePriceProperty().asObject());
        supplierColumn.setCellValueFactory(cellData -> cellData.getValue().supplierProperty());
        locationColumn.setCellValueFactory(cellData -> cellData.getValue().locationProperty());

        // Подсветка строк с низким запасом
        partsTable.setRowFactory(tv -> new TableRow<SparePart>() {
            @Override
            protected void updateItem(SparePart part, boolean empty) {
                super.updateItem(part, empty);
                if (part == null || empty) {
                    setStyle("");
                } else if (part.isLowStock()) {
                    setStyle("-fx-background-color: #ffeaa7;");
                } else {
                    setStyle("");
                }
            }
        });

        // Форматирование цен
        purchaseColumn.setCellFactory(column -> new TableCell<SparePart, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f руб.", price));
                }
            }
        });

        saleColumn.setCellFactory(column -> new TableCell<SparePart, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f руб.", price));
                }
            }
        });
    }

    private void setupFilters() {
        categoryFilter.getItems().addAll("Все категории");
        categoryFilter.getItems().addAll(partDAO.getAllCategories());
        categoryFilter.setValue("Все категории");

        categoryCombo.getItems().addAll(partDAO.getAllCategories());
        if (!categoryCombo.getItems().isEmpty()) {
            categoryCombo.setValue(categoryCombo.getItems().get(0));
        }
    }

    private void loadParts() {
        partsList.clear();
        partsList.addAll(partDAO.getAllParts());
        partsTable.setItems(partsList);
    }

    private void setupStatistics() {
        int total = partDAO.getTotalPartCount();
        int lowStock = partDAO.getLowStockCount();
        double totalValue = partDAO.getTotalInventoryValue();

        totalPartsLabel.setText(String.valueOf(total));
        lowStockLabel.setText(String.valueOf(lowStock));
        totalValueLabel.setText(String.format("%.2f руб.", totalValue));
    }

    private void setupTableSelectionListener() {
        partsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        showPartDetails(newValue);
                    }
                }
        );
    }

    private void showPartDetails(SparePart part) {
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

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        String category = categoryFilter.getValue();
        boolean lowStockOnly = lowStockCheck.isSelected();

        partsList.clear();
        partsList.addAll(partDAO.searchParts(searchTerm, category, lowStockOnly));
    }

    @FXML
    private void handleSavePart() {
        SparePart part = new SparePart();

        try {
            part.setName(nameField.getText());
            part.setCategory(categoryCombo.getValue());
            part.setManufacturer(manufacturerField.getText());
            part.setPartNumber(partNumberField.getText());
            part.setQuantity(Integer.parseInt(quantityField.getText()));
            part.setMinQuantity(Integer.parseInt(minQuantityField.getText()));
            part.setPurchasePrice(Double.parseDouble(purchasePriceField.getText()));
            part.setSalePrice(Double.parseDouble(salePriceField.getText()));
            part.setSupplier(supplierField.getText());
            part.setLocation(locationField.getText());
            part.setDescription(descriptionArea.getText());

            SparePart selected = partsTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                // Редактирование
                part.setId(selected.getId());
                if (partDAO.updatePart(part)) {
                    loadParts();
                    clearForm();
                    showAlert("Запчасть успешно обновлена");
                }
            } else {
                // Добавление
                if (partDAO.createPart(part)) {
                    loadParts();
                    clearForm();
                    showAlert("Запчасть успешно добавлена");
                }
            }
        } catch (NumberFormatException e) {
            showAlert("Пожалуйста, введите корректные числовые значения");
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        partsTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleAddPart() {
        showPartDialog(null);
    }

    @FXML
    private void handleEditPart() {
        SparePart selected = partsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showPartDialog(selected);
        } else {
            showAlert("Выберите запчасть для редактирования");
        }
    }

    @FXML
    private void handleDeletePart() {
        SparePart selected = partsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Подтверждение");
            confirm.setHeaderText("Удаление запчасти");
            confirm.setContentText("Вы уверены, что хотите удалить запчасть \"" +
                    selected.getName() + "\"?");

            if (confirm.showAndWait().get() == ButtonType.OK) {
                if (partDAO.deletePart(selected.getId())) {
                    loadParts();
                    clearForm();
                    showAlert("Запчасть удалена");
                }
            }
        }
    }

    @FXML
    private void handleOrderFromSupplier() {
        System.out.println("Заказ у поставщика...");
    }

    @FXML
    private void handleInventory() {
        System.out.println("Инвентаризация...");
    }

    @FXML
    private void handleStockReport() {
        System.out.println("Отчет по остаткам...");
    }

    @FXML
    private void handleExportExcel() {
        System.out.println("Экспорт в Excel...");
    }

    @FXML
    private void handleImport() {
        System.out.println("Импорт запчастей...");
    }

    @FXML
    private void handlePrintLabels() {
        System.out.println("Печать ценников...");
    }

    private void showPartDialog(SparePart part) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/repairshop/view/part_dialog.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle(part == null ? "Добавить запчасть" : "Редактировать запчасть");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(partsTable.getScene().getWindow());

            Scene scene = new Scene(loader.load());
            dialogStage.setScene(scene);

            PartDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setPart(part);

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                SparePart updatedPart = controller.getPart();
                if (part == null) {
                    // Добавление новой запчасти
                    if (partDAO.createPart(updatedPart)) {
                        loadParts();
                        showAlert("Запчасть успешно добавлена");
                    }
                } else {
                    // Редактирование существующей
                    updatedPart.setId(part.getId());
                    if (partDAO.updatePart(updatedPart)) {
                        loadParts();
                        showAlert("Запчасть успешно обновлена");
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка при открытии диалога: " + e.getMessage());
        }
    }

    private void clearForm() {
        nameField.clear();
        manufacturerField.clear();
        partNumberField.clear();
        quantityField.clear();
        minQuantityField.clear();
        purchasePriceField.clear();
        salePriceField.clear();
        supplierField.clear();
        locationField.clear();
        descriptionArea.clear();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}