package repairshop.model;

import javafx.beans.property.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Repair {
    // Поля для хранения данных
    private int id;
    private int orderId;
    private int technicianId;
    private LocalDate repairDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String description;
    private double laborCost;
    private String repairType;
    private String complexity;
    private String status;
    private String notes;
    private String result;
    private double estimatedHours;
    private double actualHours;
    private String technicianName;
    private String orderNumber;
    private String deviceInfo;

    // Список использованных запчастей
    private List<SparePart> usedParts = new ArrayList<>();

    // JavaFX свойства
    private final IntegerProperty idProperty = new SimpleIntegerProperty();
    private final IntegerProperty orderIdProperty = new SimpleIntegerProperty();
    private final IntegerProperty technicianIdProperty = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> repairDateProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDateTime> startTimeProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDateTime> endTimeProperty = new SimpleObjectProperty<>();
    private final StringProperty descriptionProperty = new SimpleStringProperty();
    private final DoubleProperty laborCostProperty = new SimpleDoubleProperty();
    private final StringProperty repairTypeProperty = new SimpleStringProperty();
    private final StringProperty complexityProperty = new SimpleStringProperty();
    private final StringProperty statusProperty = new SimpleStringProperty();
    private final StringProperty notesProperty = new SimpleStringProperty();
    private final StringProperty resultProperty = new SimpleStringProperty();
    private final DoubleProperty estimatedHoursProperty = new SimpleDoubleProperty();
    private final DoubleProperty actualHoursProperty = new SimpleDoubleProperty();
    private final StringProperty technicianNameProperty = new SimpleStringProperty();
    private final StringProperty orderNumberProperty = new SimpleStringProperty();
    private final StringProperty deviceInfoProperty = new SimpleStringProperty();

    // Конструкторы
    public Repair() {
        this.repairDate = LocalDate.now();
        this.startTime = LocalDateTime.now();
        this.status = "IN_PROGRESS";
        this.laborCost = 0.0;
        this.estimatedHours = 1.0;
        this.actualHours = 0.0;

        updatePropertiesFromFields();
    }

    public Repair(int orderId, int technicianId, String description) {
        this();
        this.orderId = orderId;
        this.technicianId = technicianId;
        this.description = description;

        updatePropertiesFromFields();
    }

    public Repair(int orderId, int technicianId, LocalDate repairDate, String description) {
        this(orderId, technicianId, description);
        this.repairDate = repairDate;

        updatePropertiesFromFields();
    }

    // Метод для синхронизации полей с properties
    private void updatePropertiesFromFields() {
        idProperty.set(id);
        orderIdProperty.set(orderId);
        technicianIdProperty.set(technicianId);
        repairDateProperty.set(repairDate);
        startTimeProperty.set(startTime);
        endTimeProperty.set(endTime);
        descriptionProperty.set(description);
        laborCostProperty.set(laborCost);
        repairTypeProperty.set(repairType);
        complexityProperty.set(complexity);
        statusProperty.set(status);
        notesProperty.set(notes);
        resultProperty.set(result);
        estimatedHoursProperty.set(estimatedHours);
        actualHoursProperty.set(actualHours);
        technicianNameProperty.set(technicianName);
        orderNumberProperty.set(orderNumber);
        deviceInfoProperty.set(deviceInfo);
    }

    // Стандартные геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) {
        this.id = id;
        this.idProperty.set(id);
    }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) {
        this.orderId = orderId;
        this.orderIdProperty.set(orderId);
    }

    public int getTechnicianId() { return technicianId; }
    public void setTechnicianId(int technicianId) {
        this.technicianId = technicianId;
        this.technicianIdProperty.set(technicianId);
    }

    public LocalDate getRepairDate() { return repairDate; }
    public void setRepairDate(LocalDate repairDate) {
        this.repairDate = repairDate;
        this.repairDateProperty.set(repairDate);
    }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
        this.startTimeProperty.set(startTime);
    }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
        this.endTimeProperty.set(endTime);
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
        this.descriptionProperty.set(description);
    }

    public double getLaborCost() { return laborCost; }
    public void setLaborCost(double laborCost) {
        this.laborCost = laborCost;
        this.laborCostProperty.set(laborCost);
    }

    public String getRepairType() { return repairType; }
    public void setRepairType(String repairType) {
        this.repairType = repairType;
        this.repairTypeProperty.set(repairType);
    }

    public String getComplexity() { return complexity; }
    public void setComplexity(String complexity) {
        this.complexity = complexity;
        this.complexityProperty.set(complexity);
    }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        this.status = status;
        this.statusProperty.set(status);
    }

    public String getNotes() { return notes; }
    public void setNotes(String notes) {
        this.notes = notes;
        this.notesProperty.set(notes);
    }

    public String getResult() { return result; }
    public void setResult(String result) {
        this.result = result;
        this.resultProperty.set(result);
    }

    public double getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(double estimatedHours) {
        this.estimatedHours = estimatedHours;
        this.estimatedHoursProperty.set(estimatedHours);
    }

    public double getActualHours() { return actualHours; }
    public void setActualHours(double actualHours) {
        this.actualHours = actualHours;
        this.actualHoursProperty.set(actualHours);
    }

    public String getTechnicianName() { return technicianName; }
    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
        this.technicianNameProperty.set(technicianName);
    }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
        this.orderNumberProperty.set(orderNumber);
    }

    public String getDeviceInfo() { return deviceInfo; }
    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
        this.deviceInfoProperty.set(deviceInfo);
    }

    // Геттеры для JavaFX свойств
    public IntegerProperty idProperty() { return idProperty; }
    public IntegerProperty orderIdProperty() { return orderIdProperty; }
    public IntegerProperty technicianIdProperty() { return technicianIdProperty; }
    public ObjectProperty<LocalDate> repairDateProperty() { return repairDateProperty; }
    public ObjectProperty<LocalDateTime> startTimeProperty() { return startTimeProperty; }
    public ObjectProperty<LocalDateTime> endTimeProperty() { return endTimeProperty; }
    public StringProperty descriptionProperty() { return descriptionProperty; }
    public DoubleProperty laborCostProperty() { return laborCostProperty; }
    public StringProperty repairTypeProperty() { return repairTypeProperty; }
    public StringProperty complexityProperty() { return complexityProperty; }
    public StringProperty statusProperty() { return statusProperty; }
    public StringProperty notesProperty() { return notesProperty; }
    public StringProperty resultProperty() { return resultProperty; }
    public DoubleProperty estimatedHoursProperty() { return estimatedHoursProperty; }
    public DoubleProperty actualHoursProperty() { return actualHoursProperty; }
    public StringProperty technicianNameProperty() { return technicianNameProperty; }
    public StringProperty orderNumberProperty() { return orderNumberProperty; }
    public StringProperty deviceInfoProperty() { return deviceInfoProperty; }

    // Методы для работы с запчастями
    public List<SparePart> getUsedParts() { return usedParts; }
    public void setUsedParts(List<SparePart> usedParts) { this.usedParts = usedParts; }

    public void addUsedPart(SparePart part) {
        this.usedParts.add(part);
    }

    public void removeUsedPart(SparePart part) {
        this.usedParts.remove(part);
    }

    public void clearUsedParts() {
        this.usedParts.clear();
    }

    // Вспомогательные методы
    public double getTotalPartsCost() {
        if (usedParts == null || usedParts.isEmpty()) {
            return 0;
        }
        return usedParts.stream()
                .mapToDouble(SparePart::getSalePrice)
                .sum();
    }

    public double getTotalCost() {
        return getLaborCost() + getTotalPartsCost();
    }

    public double getEfficiency() {
        if (getActualHours() == 0) return 0;
        return (getEstimatedHours() / getActualHours()) * 100;
    }

    public boolean isCompleted() {
        return "COMPLETED".equals(getStatus());
    }

    public boolean isInProgress() {
        return "IN_PROGRESS".equals(getStatus());
    }

    public void completeRepair(String result) {
        this.endTime = LocalDateTime.now();
        this.status = "COMPLETED";
        this.result = result;

        // Рассчитываем фактическое время работы
        if (getStartTime() != null && getEndTime() != null) {
            long hours = java.time.Duration.between(getStartTime(), getEndTime()).toHours();
            this.actualHours = hours;
            this.actualHoursProperty.set(hours);
        }

        updatePropertiesFromFields();
    }

    public String getStatusDisplay() {
        switch (getStatus()) {
            case "PENDING": return "В ожидании";
            case "IN_PROGRESS": return "В работе";
            case "COMPLETED": return "Завершен";
            case "CANCELLED": return "Отменен";
            default: return getStatus();
        }
    }

    public String getComplexityDisplay() {
        switch (getComplexity()) {
            case "LOW": return "Низкая";
            case "MEDIUM": return "Средняя";
            case "HIGH": return "Высокая";
            default: return getComplexity();
        }
    }

    public String getRepairTypeDisplay() {
        switch (getRepairType()) {
            case "DIAGNOSTICS": return "Диагностика";
            case "REPAIR": return "Ремонт";
            case "MAINTENANCE": return "Обслуживание";
            case "UPGRADE": return "Апгрейд";
            default: return getRepairType();
        }
    }

    public String getFormattedLaborCost() {
        return String.format("%.2f руб.", getLaborCost());
    }

    public String getFormattedTotalCost() {
        return String.format("%.2f руб.", getTotalCost());
    }

    public String getFormattedStartTime() {
        if (getStartTime() == null) return "Не указано";
        return getStartTime().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    public String getFormattedEndTime() {
        if (getEndTime() == null) return "Не указано";
        return getEndTime().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    @Override
    public String toString() {
        return String.format("Ремонт #%d (Заказ #%d)", getId(), getOrderId());
    }
}