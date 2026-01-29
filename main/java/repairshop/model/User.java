package repairshop.model;

import javafx.beans.property.*;
import java.time.LocalDateTime;

public class User {
    // Поля для хранения данных
    private int id;
    private String username;
    private String passwordHash;
    private String email;
    private String fullName;
    private String role;
    private String phone;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    private String department;
    private String position;
    private double salary;
    private String address;
    private String notes;
    private int failedLoginAttempts;
    private boolean isLocked;

    // JavaFX свойства
    private final IntegerProperty idProperty = new SimpleIntegerProperty();
    private final StringProperty usernameProperty = new SimpleStringProperty();
    private final StringProperty passwordHashProperty = new SimpleStringProperty();
    private final StringProperty emailProperty = new SimpleStringProperty();
    private final StringProperty fullNameProperty = new SimpleStringProperty();
    private final StringProperty roleProperty = new SimpleStringProperty();
    private final StringProperty phoneProperty = new SimpleStringProperty();
    private final BooleanProperty isActiveProperty = new SimpleBooleanProperty();
    private final ObjectProperty<LocalDateTime> createdAtProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDateTime> lastLoginProperty = new SimpleObjectProperty<>();
    private final StringProperty departmentProperty = new SimpleStringProperty();
    private final StringProperty positionProperty = new SimpleStringProperty();
    private final DoubleProperty salaryProperty = new SimpleDoubleProperty();
    private final StringProperty addressProperty = new SimpleStringProperty();
    private final StringProperty notesProperty = new SimpleStringProperty();
    private final IntegerProperty failedLoginAttemptsProperty = new SimpleIntegerProperty();
    private final BooleanProperty isLockedProperty = new SimpleBooleanProperty();

    // Конструкторы
    public User() {
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
        this.failedLoginAttempts = 0;
        this.isLocked = false;
        this.role = "USER";

        updatePropertiesFromFields();
    }

    public User(String username, String passwordHash, String email, String fullName,
                String role, String phone) {
        this();
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.phone = phone;

        updatePropertiesFromFields();
    }

    // Метод для синхронизации полей с properties
    private void updatePropertiesFromFields() {
        idProperty.set(id);
        usernameProperty.set(username);
        passwordHashProperty.set(passwordHash);
        emailProperty.set(email);
        fullNameProperty.set(fullName);
        roleProperty.set(role);
        phoneProperty.set(phone);
        isActiveProperty.set(isActive);
        createdAtProperty.set(createdAt);
        lastLoginProperty.set(lastLogin);
        departmentProperty.set(department);
        positionProperty.set(position);
        salaryProperty.set(salary);
        addressProperty.set(address);
        notesProperty.set(notes);
        failedLoginAttemptsProperty.set(failedLoginAttempts);
        isLockedProperty.set(isLocked);
    }

    // Стандартные геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) {
        this.id = id;
        this.idProperty.set(id);
    }

    public String getUsername() { return username; }
    public void setUsername(String username) {
        this.username = username;
        this.usernameProperty.set(username);
    }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
        this.passwordHashProperty.set(passwordHash);
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        this.email = email;
        this.emailProperty.set(email);
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) {
        this.fullName = fullName;
        this.fullNameProperty.set(fullName);
    }

    public String getRole() { return role; }
    public void setRole(String role) {
        this.role = role;
        this.roleProperty.set(role);
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) {
        this.phone = phone;
        this.phoneProperty.set(phone);
    }

    public boolean isActive() { return isActive; }
    public void setActive(boolean isActive) {
        this.isActive = isActive;
        this.isActiveProperty.set(isActive);
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
        this.createdAtProperty.set(createdAt);
    }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
        this.lastLoginProperty.set(lastLogin);
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) {
        this.department = department;
        this.departmentProperty.set(department);
    }

    public String getPosition() { return position; }
    public void setPosition(String position) {
        this.position = position;
        this.positionProperty.set(position);
    }

    public double getSalary() { return salary; }
    public void setSalary(double salary) {
        this.salary = salary;
        this.salaryProperty.set(salary);
    }

    public String getAddress() { return address; }
    public void setAddress(String address) {
        this.address = address;
        this.addressProperty.set(address);
    }

    public String getNotes() { return notes; }
    public void setNotes(String notes) {
        this.notes = notes;
        this.notesProperty.set(notes);
    }

    public int getFailedLoginAttempts() { return failedLoginAttempts; }
    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
        this.failedLoginAttemptsProperty.set(failedLoginAttempts);
    }

    public boolean isLocked() { return isLocked; }
    public void setLocked(boolean isLocked) {
        this.isLocked = isLocked;
        this.isLockedProperty.set(isLocked);
    }

    // Геттеры для JavaFX свойств
    public IntegerProperty idProperty() { return idProperty; }
    public StringProperty usernameProperty() { return usernameProperty; }
    public StringProperty passwordHashProperty() { return passwordHashProperty; }
    public StringProperty emailProperty() { return emailProperty; }
    public StringProperty fullNameProperty() { return fullNameProperty; }
    public StringProperty roleProperty() { return roleProperty; }
    public StringProperty phoneProperty() { return phoneProperty; }
    public BooleanProperty isActiveProperty() { return isActiveProperty; }
    public ObjectProperty<LocalDateTime> createdAtProperty() { return createdAtProperty; }
    public ObjectProperty<LocalDateTime> lastLoginProperty() { return lastLoginProperty; }
    public StringProperty departmentProperty() { return departmentProperty; }
    public StringProperty positionProperty() { return positionProperty; }
    public DoubleProperty salaryProperty() { return salaryProperty; }
    public StringProperty addressProperty() { return addressProperty; }
    public StringProperty notesProperty() { return notesProperty; }
    public IntegerProperty failedLoginAttemptsProperty() { return failedLoginAttemptsProperty; }
    public BooleanProperty isLockedProperty() { return isLockedProperty; }

    // Вспомогательные методы
    public void incrementFailedLoginAttempts() {
        this.failedLoginAttempts++;
        this.failedLoginAttemptsProperty.set(this.failedLoginAttempts);
        if (this.failedLoginAttempts >= 5) {
            setLocked(true);
        }
    }

    public void resetFailedLoginAttempts() {
        this.failedLoginAttempts = 0;
        this.failedLoginAttemptsProperty.set(0);
        setLocked(false);
    }

    public void updateLastLogin() {
        this.lastLogin = LocalDateTime.now();
        this.lastLoginProperty.set(this.lastLogin);
    }

    public String getRoleDisplay() {
        switch (getRole()) {
            case "ADMIN": return "Администратор";
            case "MANAGER": return "Менеджер";
            case "TECHNICIAN": return "Техник";
            case "RECEPTIONIST": return "Приемщик";
            case "ACCOUNTANT": return "Бухгалтер";
            case "USER": return "Пользователь";
            default: return getRole();
        }
    }

    public boolean hasPermission(String requiredRole) {
        // Иерархия прав доступа
        java.util.Map<String, Integer> roleHierarchy = new java.util.HashMap<>();
        roleHierarchy.put("ADMIN", 5);
        roleHierarchy.put("MANAGER", 4);
        roleHierarchy.put("ACCOUNTANT", 3);
        roleHierarchy.put("TECHNICIAN", 2);
        roleHierarchy.put("RECEPTIONIST", 1);
        roleHierarchy.put("USER", 0);

        int userLevel = roleHierarchy.getOrDefault(getRole(), 0);
        int requiredLevel = roleHierarchy.getOrDefault(requiredRole, 0);

        return userLevel >= requiredLevel;
    }

    public boolean canManageUsers() {
        return hasPermission("MANAGER");
    }

    public boolean canManageOrders() {
        return hasPermission("RECEPTIONIST");
    }

    public boolean canManageRepairs() {
        return hasPermission("TECHNICIAN");
    }

    public boolean canViewReports() {
        return hasPermission("MANAGER");
    }

    public String getStatusDisplay() {
        if (isLocked()) return "Заблокирован";
        if (!isActive()) return "Неактивен";
        return "Активен";
    }

    public String getFormattedCreatedAt() {
        if (getCreatedAt() == null) return "Не указано";
        return getCreatedAt().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    public String getFormattedLastLogin() {
        if (getLastLogin() == null) return "Никогда";
        return getLastLogin().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }

    public String getFormattedSalary() {
        return String.format("%.2f руб.", getSalary());
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", getFullName(), getRoleDisplay());
    }
}