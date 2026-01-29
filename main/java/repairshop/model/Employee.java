package repairshop.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Employee {
    private final IntegerProperty idProperty = new SimpleIntegerProperty();
    private final StringProperty fullNameProperty = new SimpleStringProperty();
    private final StringProperty positionProperty = new SimpleStringProperty();
    private final StringProperty phoneProperty = new SimpleStringProperty();
    private final StringProperty emailProperty = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> hireDateProperty = new SimpleObjectProperty<>();
    private final DoubleProperty hourlyRateProperty = new SimpleDoubleProperty();
    private final DoubleProperty hoursWorkedProperty = new SimpleDoubleProperty();
    private final DoubleProperty salaryProperty = new SimpleDoubleProperty();
    private final StringProperty specializationProperty = new SimpleStringProperty();
    private final StringProperty statusProperty = new SimpleStringProperty();
    private final StringProperty addressProperty = new SimpleStringProperty();
    private final StringProperty passportProperty = new SimpleStringProperty();
    private final StringProperty innProperty = new SimpleStringProperty();
    private final StringProperty bankAccountProperty = new SimpleStringProperty();
    private final BooleanProperty isActiveProperty = new SimpleBooleanProperty();
    private final StringProperty notesProperty = new SimpleStringProperty();
    private final StringProperty departmentProperty = new SimpleStringProperty();

    // Конструкторы
    public Employee() {
        this.hireDateProperty.set(LocalDate.now());
        this.isActiveProperty.set(true);
        this.hoursWorkedProperty.set(0);
        this.salaryProperty.set(0);
        this.statusProperty.set("ACTIVE");
        this.hourlyRateProperty.set(500);
    }

    public Employee(String fullName, String position, String phone, double hourlyRate) {
        this();
        setFullName(fullName);
        setPosition(position);
        setPhone(phone);
        setHourlyRate(hourlyRate);
    }

    // Геттеры для полей
    public int getId() { return idProperty.get(); }
    public String getFullName() { return fullNameProperty.get(); }
    public String getPosition() { return positionProperty.get(); }
    public String getPhone() { return phoneProperty.get(); }
    public String getEmail() { return emailProperty.get(); }
    public LocalDate getHireDate() { return hireDateProperty.get(); }
    public double getHourlyRate() { return hourlyRateProperty.get(); }
    public double getHoursWorked() { return hoursWorkedProperty.get(); }
    public double getSalary() { return salaryProperty.get(); }
    public String getSpecialization() { return specializationProperty.get(); }
    public String getStatus() { return statusProperty.get(); }
    public String getAddress() { return addressProperty.get(); }
    public String getPassport() { return passportProperty.get(); }
    public String getInn() { return innProperty.get(); }
    public String getBankAccount() { return bankAccountProperty.get(); }
    public boolean isActive() { return isActiveProperty.get(); }
    public String getNotes() { return notesProperty.get(); }
    public String getDepartment() { return departmentProperty.get(); }

    // Сеттеры для полей
    public void setId(int id) { idProperty.set(id); }
    public void setFullName(String fullName) { fullNameProperty.set(fullName); }
    public void setPosition(String position) { positionProperty.set(position); }
    public void setPhone(String phone) { phoneProperty.set(phone); }
    public void setEmail(String email) { emailProperty.set(email); }
    public void setHireDate(LocalDate hireDate) { hireDateProperty.set(hireDate); }
    public void setHourlyRate(double hourlyRate) {
        hourlyRateProperty.set(hourlyRate);
        calculateSalary();
    }
    public void setHoursWorked(double hoursWorked) {
        hoursWorkedProperty.set(hoursWorked);
        calculateSalary();
    }
    public void setSalary(double salary) { salaryProperty.set(salary); }
    public void setSpecialization(String specialization) { specializationProperty.set(specialization); }
    public void setStatus(String status) { statusProperty.set(status); }
    public void setAddress(String address) { addressProperty.set(address); }
    public void setPassport(String passport) { passportProperty.set(passport); }
    public void setInn(String inn) { innProperty.set(inn); }
    public void setBankAccount(String bankAccount) { bankAccountProperty.set(bankAccount); }
    public void setActive(boolean isActive) { isActiveProperty.set(isActive); }
    public void setNotes(String notes) { notesProperty.set(notes); }
    public void setDepartment(String department) { departmentProperty.set(department); }

    // JavaFX свойства
    public IntegerProperty idProperty() { return idProperty; }
    public StringProperty fullNameProperty() { return fullNameProperty; }
    public StringProperty positionProperty() { return positionProperty; }
    public StringProperty phoneProperty() { return phoneProperty; }
    public StringProperty emailProperty() { return emailProperty; }
    public ObjectProperty<LocalDate> hireDateProperty() { return hireDateProperty; }
    public DoubleProperty hourlyRateProperty() { return hourlyRateProperty; }
    public DoubleProperty hoursWorkedProperty() { return hoursWorkedProperty; }
    public DoubleProperty salaryProperty() { return salaryProperty; }
    public StringProperty specializationProperty() { return specializationProperty; }
    public StringProperty statusProperty() { return statusProperty; }
    public StringProperty addressProperty() { return addressProperty; }
    public StringProperty passportProperty() { return passportProperty; }
    public StringProperty innProperty() { return innProperty; }
    public StringProperty bankAccountProperty() { return bankAccountProperty; }
    public BooleanProperty isActiveProperty() { return isActiveProperty; }
    public StringProperty notesProperty() { return notesProperty; }
    public StringProperty departmentProperty() { return departmentProperty; }

    // Вспомогательные методы
    public void addHours(double hours) {
        setHoursWorked(getHoursWorked() + hours);
    }

    public void calculateSalary() {
        setSalary(getHoursWorked() * getHourlyRate());
    }

    public String getPositionDisplay() {
        switch (getPosition()) {
            case "ADMIN": return "Администратор";
            case "MANAGER": return "Менеджер";
            case "TECHNICIAN": return "Техник";
            case "RECEPTIONIST": return "Приемщик";
            case "ACCOUNTANT": return "Бухгалтер";
            default: return getPosition();
        }
    }

    public String getStatusDisplay() {
        switch (getStatus()) {
            case "ACTIVE": return "Работает";
            case "VACATION": return "В отпуске";
            case "SICK_LEAVE": return "На больничном";
            case "INACTIVE": return "Неактивен";
            default: return getStatus();
        }
    }

    public String getStatusEmoji() {
        switch (getStatus()) {
            case "ACTIVE": return "🟢";
            case "VACATION": return "🟡";
            case "SICK_LEAVE": return "🔴";
            case "INACTIVE": return "⚫";
            default: return "⚫";
        }
    }

    public String getFormattedHourlyRate() {
        return String.format("%.0f руб./час", getHourlyRate());
    }

    public String getFormattedSalary() {
        return String.format("%.2f руб.", getSalary());
    }

    public int getWorkExperienceYears() {
        if (getHireDate() == null) return 0;
        return LocalDate.now().getYear() - getHireDate().getYear();
    }

    public String getFormattedHireDate() {
        if (getHireDate() == null) return "Не указано";
        return getHireDate().toString();
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", getFullName(), getPositionDisplay());
    }
}