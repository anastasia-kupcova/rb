package repairshop.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class SparePart {
    // Поля для хранения данных
    private int id;
    private String name;
    private String category;
    private String manufacturer;
    private String partNumber;
    private int quantity;
    private int minQuantity;
    private double purchasePrice;
    private double salePrice;
    private String supplier;
    private String location;
    private String description;
    private LocalDate lastRestocked;
    private boolean isActive;

    // JavaFX свойства
    private final IntegerProperty idProperty = new SimpleIntegerProperty();
    private final StringProperty nameProperty = new SimpleStringProperty();
    private final StringProperty categoryProperty = new SimpleStringProperty();
    private final StringProperty manufacturerProperty = new SimpleStringProperty();
    private final StringProperty partNumberProperty = new SimpleStringProperty();
    private final IntegerProperty quantityProperty = new SimpleIntegerProperty();
    private final IntegerProperty minQuantityProperty = new SimpleIntegerProperty();
    private final DoubleProperty purchasePriceProperty = new SimpleDoubleProperty();
    private final DoubleProperty salePriceProperty = new SimpleDoubleProperty();
    private final StringProperty supplierProperty = new SimpleStringProperty();
    private final StringProperty locationProperty = new SimpleStringProperty();
    private final StringProperty descriptionProperty = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> lastRestockedProperty = new SimpleObjectProperty<>();
    private final BooleanProperty isActiveProperty = new SimpleBooleanProperty();

    // Конструкторы
    public SparePart() {
        this.quantity = 0;
        this.minQuantity = 5;
        this.isActive = true;
        this.lastRestocked = LocalDate.now();

        updatePropertiesFromFields();
    }

    public SparePart(String name, String category, double purchasePrice, double salePrice) {
        this();
        this.name = name;
        this.category = category;
        this.purchasePrice = purchasePrice;
        this.salePrice = salePrice;

        updatePropertiesFromFields();
    }

    // Метод для синхронизации полей с properties
    private void updatePropertiesFromFields() {
        idProperty.set(id);
        nameProperty.set(name);
        categoryProperty.set(category);
        manufacturerProperty.set(manufacturer);
        partNumberProperty.set(partNumber);
        quantityProperty.set(quantity);
        minQuantityProperty.set(minQuantity);
        purchasePriceProperty.set(purchasePrice);
        salePriceProperty.set(salePrice);
        supplierProperty.set(supplier);
        locationProperty.set(location);
        descriptionProperty.set(description);
        lastRestockedProperty.set(lastRestocked);
        isActiveProperty.set(isActive);
    }

    // Стандартные геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) {
        this.id = id;
        this.idProperty.set(id);
    }

    public String getName() { return name; }
    public void setName(String name) {
        this.name = name;
        this.nameProperty.set(name);
    }

    public String getCategory() { return category; }
    public void setCategory(String category) {
        this.category = category;
        this.categoryProperty.set(category);
    }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
        this.manufacturerProperty.set(manufacturer);
    }

    public String getPartNumber() { return partNumber; }
    public void setPartNumber(String partNumber) {
        this.partNumber = partNumber;
        this.partNumberProperty.set(partNumber);
    }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.quantityProperty.set(quantity);
    }

    public int getMinQuantity() { return minQuantity; }
    public void setMinQuantity(int minQuantity) {
        this.minQuantity = minQuantity;
        this.minQuantityProperty.set(minQuantity);
    }

    public double getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(double purchasePrice) {
        this.purchasePrice = purchasePrice;
        this.purchasePriceProperty.set(purchasePrice);
    }

    public double getSalePrice() { return salePrice; }
    public void setSalePrice(double salePrice) {
        this.salePrice = salePrice;
        this.salePriceProperty.set(salePrice);
    }

    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) {
        this.supplier = supplier;
        this.supplierProperty.set(supplier);
    }

    public String getLocation() { return location; }
    public void setLocation(String location) {
        this.location = location;
        this.locationProperty.set(location);
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
        this.descriptionProperty.set(description);
    }

    public LocalDate getLastRestocked() { return lastRestocked; }
    public void setLastRestocked(LocalDate lastRestocked) {
        this.lastRestocked = lastRestocked;
        this.lastRestockedProperty.set(lastRestocked);
    }

    public boolean isActive() { return isActive; }
    public void setActive(boolean isActive) {
        this.isActive = isActive;
        this.isActiveProperty.set(isActive);
    }

    // Геттеры для JavaFX свойств
    public IntegerProperty idProperty() { return idProperty; }
    public StringProperty nameProperty() { return nameProperty; }
    public StringProperty categoryProperty() { return categoryProperty; }
    public StringProperty manufacturerProperty() { return manufacturerProperty; }
    public StringProperty partNumberProperty() { return partNumberProperty; }
    public IntegerProperty quantityProperty() { return quantityProperty; }
    public IntegerProperty minQuantityProperty() { return minQuantityProperty; }
    public DoubleProperty purchasePriceProperty() { return purchasePriceProperty; }
    public DoubleProperty salePriceProperty() { return salePriceProperty; }
    public StringProperty supplierProperty() { return supplierProperty; }
    public StringProperty locationProperty() { return locationProperty; }
    public StringProperty descriptionProperty() { return descriptionProperty; }
    public ObjectProperty<LocalDate> lastRestockedProperty() { return lastRestockedProperty; }
    public BooleanProperty isActiveProperty() { return isActiveProperty; }

    // Вспомогательные методы
    public boolean isLowStock() {
        return getQuantity() <= getMinQuantity();
    }

    public double getTotalValue() {
        return getQuantity() * getPurchasePrice();
    }

    public double getProfitMargin() {
        if (getPurchasePrice() == 0) return 0;
        return ((getSalePrice() - getPurchasePrice()) / getPurchasePrice()) * 100;
    }

    public String getStockStatus() {
        if (getQuantity() == 0) return "Нет в наличии";
        if (isLowStock()) return "Мало";
        return "В наличии";
    }

    public String getFormattedPurchasePrice() {
        return String.format("%.2f руб.", getPurchasePrice());
    }

    public String getFormattedSalePrice() {
        return String.format("%.2f руб.", getSalePrice());
    }

    public String getFormattedTotalValue() {
        return String.format("%.2f руб.", getTotalValue());
    }

    public String getCategoryDisplay() {
        switch (getCategory()) {
            case "DISPLAY": return "Экраны";
            case "BATTERY": return "Батареи";
            case "CASE": return "Корпуса";
            case "BOARD": return "Платы";
            case "CONNECTOR": return "Разъемы";
            case "TOOL": return "Инструменты";
            case "OTHER": return "Другое";
            default: return getCategory();
        }
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %d шт.", getName(), getCategoryDisplay(), getQuantity());
    }
}