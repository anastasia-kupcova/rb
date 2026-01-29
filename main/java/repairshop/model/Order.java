package repairshop.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Order {
    private final IntegerProperty idProperty = new SimpleIntegerProperty();
    private final StringProperty orderNumberProperty = new SimpleStringProperty();
    private final IntegerProperty clientIdProperty = new SimpleIntegerProperty();
    private final IntegerProperty deviceIdProperty = new SimpleIntegerProperty();
    private final IntegerProperty technicianIdProperty = new SimpleIntegerProperty();
    private final IntegerProperty receptionistIdProperty = new SimpleIntegerProperty();
    private final StringProperty problemDescriptionProperty = new SimpleStringProperty();
    private final StringProperty diagnosisProperty = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> acceptanceDateProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> estimatedCompletionDateProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> actualCompletionDateProperty = new SimpleObjectProperty<>();
    private final StringProperty statusProperty = new SimpleStringProperty();
    private final DoubleProperty totalCostProperty = new SimpleDoubleProperty();
    private final DoubleProperty paidAmountProperty = new SimpleDoubleProperty();
    private final StringProperty paymentStatusProperty = new SimpleStringProperty();
    private final StringProperty notesProperty = new SimpleStringProperty();
    private final StringProperty clientNameProperty = new SimpleStringProperty();
    private final StringProperty technicianNameProperty = new SimpleStringProperty();
    private final StringProperty deviceInfoProperty = new SimpleStringProperty();

    // Конструкторы
    public Order() {
        this.acceptanceDateProperty.set(LocalDate.now());
        this.statusProperty.set("NEW");
        this.paymentStatusProperty.set("UNPAID");
        this.totalCostProperty.set(0.0);
        this.paidAmountProperty.set(0.0);
    }

    public Order(String orderNumber, int clientId, int deviceId,
                 String problemDescription, int receptionistId) {
        this();
        setOrderNumber(orderNumber);
        setClientId(clientId);
        setDeviceId(deviceId);
        setProblemDescription(problemDescription);
        setReceptionistId(receptionistId);
    }

    // Геттеры для полей
    public int getId() { return idProperty.get(); }
    public String getOrderNumber() { return orderNumberProperty.get(); }
    public int getClientId() { return clientIdProperty.get(); }
    public int getDeviceId() { return deviceIdProperty.get(); }
    public int getTechnicianId() { return technicianIdProperty.get(); }
    public int getReceptionistId() { return receptionistIdProperty.get(); }
    public String getProblemDescription() { return problemDescriptionProperty.get(); }
    public String getDiagnosis() { return diagnosisProperty.get(); }
    public LocalDate getAcceptanceDate() { return acceptanceDateProperty.get(); }
    public LocalDate getEstimatedCompletionDate() { return estimatedCompletionDateProperty.get(); }
    public LocalDate getActualCompletionDate() { return actualCompletionDateProperty.get(); }
    public String getStatus() { return statusProperty.get(); }
    public double getTotalCost() { return totalCostProperty.get(); }
    public double getPaidAmount() { return paidAmountProperty.get(); }
    public String getPaymentStatus() { return paymentStatusProperty.get(); }
    public String getNotes() { return notesProperty.get(); }
    public String getClientName() { return clientNameProperty.get(); }
    public String getTechnicianName() { return technicianNameProperty.get(); }
    public String getDeviceInfo() { return deviceInfoProperty.get(); }

    // Сеттеры для полей
    public void setId(int id) { idProperty.set(id); }
    public void setOrderNumber(String orderNumber) { orderNumberProperty.set(orderNumber); }
    public void setClientId(int clientId) { clientIdProperty.set(clientId); }
    public void setDeviceId(int deviceId) { deviceIdProperty.set(deviceId); }
    public void setTechnicianId(int technicianId) { technicianIdProperty.set(technicianId); }
    public void setReceptionistId(int receptionistId) { receptionistIdProperty.set(receptionistId); }
    public void setProblemDescription(String problemDescription) { problemDescriptionProperty.set(problemDescription); }
    public void setDiagnosis(String diagnosis) { diagnosisProperty.set(diagnosis); }
    public void setAcceptanceDate(LocalDate acceptanceDate) { acceptanceDateProperty.set(acceptanceDate); }
    public void setEstimatedCompletionDate(LocalDate estimatedCompletionDate) { estimatedCompletionDateProperty.set(estimatedCompletionDate); }
    public void setActualCompletionDate(LocalDate actualCompletionDate) { actualCompletionDateProperty.set(actualCompletionDate); }
    public void setStatus(String status) { statusProperty.set(status); }
    public void setTotalCost(double totalCost) { totalCostProperty.set(totalCost); }
    public void setPaidAmount(double paidAmount) { paidAmountProperty.set(paidAmount); }
    public void setPaymentStatus(String paymentStatus) { paymentStatusProperty.set(paymentStatus); }
    public void setNotes(String notes) { notesProperty.set(notes); }
    public void setClientName(String clientName) { clientNameProperty.set(clientName); }
    public void setTechnicianName(String technicianName) { technicianNameProperty.set(technicianName); }
    public void setDeviceInfo(String deviceInfo) { deviceInfoProperty.set(deviceInfo); }

    // JavaFX свойства
    public IntegerProperty idProperty() { return idProperty; }
    public StringProperty orderNumberProperty() { return orderNumberProperty; }
    public IntegerProperty clientIdProperty() { return clientIdProperty; }
    public IntegerProperty deviceIdProperty() { return deviceIdProperty; }
    public IntegerProperty technicianIdProperty() { return technicianIdProperty; }
    public IntegerProperty receptionistIdProperty() { return receptionistIdProperty; }
    public StringProperty problemDescriptionProperty() { return problemDescriptionProperty; }
    public StringProperty diagnosisProperty() { return diagnosisProperty; }
    public ObjectProperty<LocalDate> acceptanceDateProperty() { return acceptanceDateProperty; }
    public ObjectProperty<LocalDate> estimatedCompletionDateProperty() { return estimatedCompletionDateProperty; }
    public ObjectProperty<LocalDate> actualCompletionDateProperty() { return actualCompletionDateProperty; }
    public StringProperty statusProperty() { return statusProperty; }
    public DoubleProperty totalCostProperty() { return totalCostProperty; }
    public DoubleProperty paidAmountProperty() { return paidAmountProperty; }
    public StringProperty paymentStatusProperty() { return paymentStatusProperty; }
    public StringProperty notesProperty() { return notesProperty; }
    public StringProperty clientNameProperty() { return clientNameProperty; }
    public StringProperty technicianNameProperty() { return technicianNameProperty; }
    public StringProperty deviceInfoProperty() { return deviceInfoProperty; }

    // Вспомогательные методы
    public double getRemainingAmount() {
        return getTotalCost() - getPaidAmount();
    }

    public boolean isCompleted() {
        return "COMPLETED".equals(getStatus());
    }

    public boolean isPaid() {
        return "PAID".equals(getPaymentStatus());
    }

    public String getStatusDisplay() {
        switch (getStatus()) {
            case "NEW": return "Новый";
            case "DIAGNOSIS": return "Диагностика";
            case "WAITING_PARTS": return "Ожидает запчастей";
            case "IN_PROGRESS": return "В работе";
            case "TESTING": return "Тестирование";
            case "READY": return "Готов";
            case "COMPLETED": return "Завершен";
            case "CANCELLED": return "Отменен";
            default: return getStatus();
        }
    }

    public String getPaymentStatusDisplay() {
        switch (getPaymentStatus()) {
            case "UNPAID": return "Не оплачен";
            case "PARTIAL": return "Частично оплачен";
            case "PAID": return "Оплачен";
            default: return getPaymentStatus();
        }
    }

    public String getFormattedTotalCost() {
        return String.format("%.2f руб.", getTotalCost());
    }

    public String getFormattedPaidAmount() {
        return String.format("%.2f руб.", getPaidAmount());
    }

    public String getFormattedRemainingAmount() {
        return String.format("%.2f руб.", getRemainingAmount());
    }

    @Override
    public String toString() {
        return String.format("Заказ №%s (%s)", getOrderNumber(), getStatusDisplay());
    }
}