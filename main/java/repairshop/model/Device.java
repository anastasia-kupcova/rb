package repairshop.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Device {
    // Поля для хранения данных
    private int id;
    private String brand;
    private String model;
    private String deviceType;
    private String serialNumber;
    private String specifications;
    private LocalDate purchaseDate;
    private LocalDate warrantyUntil;
    private int clientId;
    private String clientName;
    private String condition;
    private String notes;

    // JavaFX свойства
    private final IntegerProperty idProperty = new SimpleIntegerProperty();
    private final StringProperty brandProperty = new SimpleStringProperty();
    private final StringProperty modelProperty = new SimpleStringProperty();
    private final StringProperty deviceTypeProperty = new SimpleStringProperty();
    private final StringProperty serialNumberProperty = new SimpleStringProperty();
    private final StringProperty specificationsProperty = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> purchaseDateProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> warrantyUntilProperty = new SimpleObjectProperty<>();
    private final IntegerProperty clientIdProperty = new SimpleIntegerProperty();
    private final StringProperty clientNameProperty = new SimpleStringProperty();
    private final StringProperty conditionProperty = new SimpleStringProperty();
    private final StringProperty notesProperty = new SimpleStringProperty();

    // Конструкторы
    public Device() {
        this.condition = "GOOD";
        updatePropertiesFromFields();
    }

    public Device(String brand, String model, String deviceType) {
        this();
        this.brand = brand;
        this.model = model;
        this.deviceType = deviceType;
        updatePropertiesFromFields();
    }

    public Device(String brand, String model, String deviceType, String serialNumber) {
        this(brand, model, deviceType);
        this.serialNumber = serialNumber;
        updatePropertiesFromFields();
    }

    // Метод для синхронизации полей с properties
    private void updatePropertiesFromFields() {
        idProperty.set(id);
        brandProperty.set(brand);
        modelProperty.set(model);
        deviceTypeProperty.set(deviceType);
        serialNumberProperty.set(serialNumber);
        specificationsProperty.set(specifications);
        purchaseDateProperty.set(purchaseDate);
        warrantyUntilProperty.set(warrantyUntil);
        clientIdProperty.set(clientId);
        clientNameProperty.set(clientName);
        conditionProperty.set(condition);
        notesProperty.set(notes);
    }

    // Стандартные геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) {
        this.id = id;
        this.idProperty.set(id);
    }

    public String getBrand() { return brand; }
    public void setBrand(String brand) {
        this.brand = brand;
        this.brandProperty.set(brand);
    }

    public String getModel() { return model; }
    public void setModel(String model) {
        this.model = model;
        this.modelProperty.set(model);
    }

    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
        this.deviceTypeProperty.set(deviceType);
    }

    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
        this.serialNumberProperty.set(serialNumber);
    }

    public String getSpecifications() { return specifications; }
    public void setSpecifications(String specifications) {
        this.specifications = specifications;
        this.specificationsProperty.set(specifications);
    }

    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
        this.purchaseDateProperty.set(purchaseDate);
    }

    public LocalDate getWarrantyUntil() { return warrantyUntil; }
    public void setWarrantyUntil(LocalDate warrantyUntil) {
        this.warrantyUntil = warrantyUntil;
        this.warrantyUntilProperty.set(warrantyUntil);
    }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) {
        this.clientId = clientId;
        this.clientIdProperty.set(clientId);
    }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) {
        this.clientName = clientName;
        this.clientNameProperty.set(clientName);
    }

    public String getCondition() { return condition; }
    public void setCondition(String condition) {
        this.condition = condition;
        this.conditionProperty.set(condition);
    }

    public String getNotes() { return notes; }
    public void setNotes(String notes) {
        this.notes = notes;
        this.notesProperty.set(notes);
    }

    // Геттеры для JavaFX свойств
    public IntegerProperty idProperty() { return idProperty; }
    public StringProperty brandProperty() { return brandProperty; }
    public StringProperty modelProperty() { return modelProperty; }
    public StringProperty deviceTypeProperty() { return deviceTypeProperty; }
    public StringProperty serialNumberProperty() { return serialNumberProperty; }
    public StringProperty specificationsProperty() { return specificationsProperty; }
    public ObjectProperty<LocalDate> purchaseDateProperty() { return purchaseDateProperty; }
    public ObjectProperty<LocalDate> warrantyUntilProperty() { return warrantyUntilProperty; }
    public IntegerProperty clientIdProperty() { return clientIdProperty; }
    public StringProperty clientNameProperty() { return clientNameProperty; }
    public StringProperty conditionProperty() { return conditionProperty; }
    public StringProperty notesProperty() { return notesProperty; }

    // Вспомогательные методы
    public String getFullName() {
        return getBrand() + " " + getModel();
    }

    public boolean isUnderWarranty() {
        if (getWarrantyUntil() == null) return false;
        return LocalDate.now().isBefore(getWarrantyUntil()) ||
                LocalDate.now().isEqual(getWarrantyUntil());
    }

    public String getWarrantyStatus() {
        if (getWarrantyUntil() == null) return "Без гарантии";
        return isUnderWarranty() ? "На гарантии" : "Гарантия истекла";
    }

    public String getDeviceTypeDisplay() {
        switch (getDeviceType()) {
            case "SMARTPHONE": return "Смартфон";
            case "TABLET": return "Планшет";
            case "LAPTOP": return "Ноутбук";
            case "DESKTOP": return "Компьютер";
            case "MONITOR": return "Монитор";
            case "PRINTER": return "Принтер";
            case "OTHER": return "Другое";
            default: return getDeviceType();
        }
    }

    public String getConditionDisplay() {
        switch (getCondition()) {
            case "NEW": return "Новый";
            case "GOOD": return "Хорошее";
            case "FAIR": return "Удовлетворительное";
            case "POOR": return "Плохое";
            case "BROKEN": return "Сломан";
            default: return getCondition();
        }
    }

    public String getFormattedPurchaseDate() {
        if (getPurchaseDate() == null) return "Не указано";
        return getPurchaseDate().toString();
    }

    public String getFormattedWarrantyUntil() {
        if (getWarrantyUntil() == null) return "Не указано";
        return getWarrantyUntil().toString();
    }

    @Override
    public String toString() {
        return String.format("%s %s (%s)", getBrand(), getModel(), getDeviceTypeDisplay());
    }
}