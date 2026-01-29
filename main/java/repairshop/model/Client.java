package repairshop.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Client {
    // Поля для хранения данных
    private int id;
    private String fullName;
    private String phone;
    private String email;
    private String address;
    private LocalDate registrationDate;
    private String clientType;
    private String notes;
    private int totalOrders;
    private double totalSpent;
    private boolean isActive;
    private String companyName;
    private String contactPerson;
    private String taxNumber;
    private String discountType;
    private double discountPercent;
    private String preferredContact;
    private String source;

    // JavaFX свойства
    private final IntegerProperty idProperty = new SimpleIntegerProperty();
    private final StringProperty fullNameProperty = new SimpleStringProperty();
    private final StringProperty phoneProperty = new SimpleStringProperty();
    private final StringProperty emailProperty = new SimpleStringProperty();
    private final StringProperty addressProperty = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> registrationDateProperty = new SimpleObjectProperty<>();
    private final StringProperty clientTypeProperty = new SimpleStringProperty();
    private final StringProperty notesProperty = new SimpleStringProperty();
    private final IntegerProperty totalOrdersProperty = new SimpleIntegerProperty();
    private final DoubleProperty totalSpentProperty = new SimpleDoubleProperty();
    private final BooleanProperty isActiveProperty = new SimpleBooleanProperty();
    private final StringProperty companyNameProperty = new SimpleStringProperty();
    private final StringProperty contactPersonProperty = new SimpleStringProperty();
    private final StringProperty taxNumberProperty = new SimpleStringProperty();
    private final StringProperty discountTypeProperty = new SimpleStringProperty();
    private final DoubleProperty discountPercentProperty = new SimpleDoubleProperty();
    private final StringProperty preferredContactProperty = new SimpleStringProperty();
    private final StringProperty sourceProperty = new SimpleStringProperty();

    // Конструкторы
    public Client() {
        this.registrationDate = LocalDate.now();
        this.clientType = "NEW";
        this.totalOrders = 0;
        this.totalSpent = 0.0;
        this.isActive = true;
        this.discountPercent = 0.0;
        this.preferredContact = "PHONE";
        this.source = "WALK_IN";

        updatePropertiesFromFields();
    }

    public Client(String fullName, String phone, String email, String address) {
        this();
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.address = address;

        updatePropertiesFromFields();
    }

    // Метод для синхронизации полей с properties
    private void updatePropertiesFromFields() {
        idProperty.set(id);
        fullNameProperty.set(fullName);
        phoneProperty.set(phone);
        emailProperty.set(email);
        addressProperty.set(address);
        registrationDateProperty.set(registrationDate);
        clientTypeProperty.set(clientType);
        notesProperty.set(notes);
        totalOrdersProperty.set(totalOrders);
        totalSpentProperty.set(totalSpent);
        isActiveProperty.set(isActive);
        companyNameProperty.set(companyName);
        contactPersonProperty.set(contactPerson);
        taxNumberProperty.set(taxNumber);
        discountTypeProperty.set(discountType);
        discountPercentProperty.set(discountPercent);
        preferredContactProperty.set(preferredContact);
        sourceProperty.set(source);
    }

    // Стандартные геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) {
        this.id = id;
        this.idProperty.set(id);
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) {
        this.fullName = fullName;
        this.fullNameProperty.set(fullName);
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) {
        this.phone = phone;
        this.phoneProperty.set(phone);
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        this.email = email;
        this.emailProperty.set(email);
    }

    public String getAddress() { return address; }
    public void setAddress(String address) {
        this.address = address;
        this.addressProperty.set(address);
    }

    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
        this.registrationDateProperty.set(registrationDate);
    }

    public String getClientType() { return clientType; }
    public void setClientType(String clientType) {
        this.clientType = clientType;
        this.clientTypeProperty.set(clientType);
    }

    public String getNotes() { return notes; }
    public void setNotes(String notes) {
        this.notes = notes;
        this.notesProperty.set(notes);
    }

    public int getTotalOrders() { return totalOrders; }
    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
        this.totalOrdersProperty.set(totalOrders);
    }

    public double getTotalSpent() { return totalSpent; }
    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
        this.totalSpentProperty.set(totalSpent);
    }

    public boolean isActive() { return isActive; }
    public void setActive(boolean isActive) {
        this.isActive = isActive;
        this.isActiveProperty.set(isActive);
    }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
        this.companyNameProperty.set(companyName);
    }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
        this.contactPersonProperty.set(contactPerson);
    }

    public String getTaxNumber() { return taxNumber; }
    public void setTaxNumber(String taxNumber) {
        this.taxNumber = taxNumber;
        this.taxNumberProperty.set(taxNumber);
    }

    public String getDiscountType() { return discountType; }
    public void setDiscountType(String discountType) {
        this.discountType = discountType;
        this.discountTypeProperty.set(discountType);
    }

    public double getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(double discountPercent) {
        this.discountPercent = discountPercent;
        this.discountPercentProperty.set(discountPercent);
    }

    public String getPreferredContact() { return preferredContact; }
    public void setPreferredContact(String preferredContact) {
        this.preferredContact = preferredContact;
        this.preferredContactProperty.set(preferredContact);
    }

    public String getSource() { return source; }
    public void setSource(String source) {
        this.source = source;
        this.sourceProperty.set(source);
    }

    // Геттеры для JavaFX свойств
    public IntegerProperty idProperty() { return idProperty; }
    public StringProperty fullNameProperty() { return fullNameProperty; }
    public StringProperty phoneProperty() { return phoneProperty; }
    public StringProperty emailProperty() { return emailProperty; }
    public StringProperty addressProperty() { return addressProperty; }
    public ObjectProperty<LocalDate> registrationDateProperty() { return registrationDateProperty; }
    public StringProperty clientTypeProperty() { return clientTypeProperty; }
    public StringProperty notesProperty() { return notesProperty; }
    public IntegerProperty totalOrdersProperty() { return totalOrdersProperty; }
    public DoubleProperty totalSpentProperty() { return totalSpentProperty; }
    public BooleanProperty isActiveProperty() { return isActiveProperty; }
    public StringProperty companyNameProperty() { return companyNameProperty; }
    public StringProperty contactPersonProperty() { return contactPersonProperty; }
    public StringProperty taxNumberProperty() { return taxNumberProperty; }
    public StringProperty discountTypeProperty() { return discountTypeProperty; }
    public DoubleProperty discountPercentProperty() { return discountPercentProperty; }
    public StringProperty preferredContactProperty() { return preferredContactProperty; }
    public StringProperty sourceProperty() { return sourceProperty; }

    // Вспомогательные методы
    public String getClientTypeDisplay() {
        switch (getClientType()) {
            case "NEW": return "Новый";
            case "REGULAR": return "Постоянный";
            case "CORPORATE": return "Юридическое лицо";
            case "VIP": return "VIP";
            default: return getClientType();
        }
    }

    public String getPreferredContactDisplay() {
        switch (getPreferredContact()) {
            case "PHONE": return "Телефон";
            case "EMAIL": return "Email";
            case "WHATSAPP": return "WhatsApp";
            case "TELEGRAM": return "Telegram";
            default: return getPreferredContact();
        }
    }

    public String getSourceDisplay() {
        switch (getSource()) {
            case "WALK_IN": return "С улицы";
            case "RECOMMENDATION": return "По рекомендации";
            case "WEBSITE": return "Сайт";
            case "SOCIAL_MEDIA": return "Соцсети";
            case "ADVERTISEMENT": return "Реклама";
            default: return getSource();
        }
    }

    public double getAverageOrderValue() {
        return getTotalOrders() > 0 ? getTotalSpent() / getTotalOrders() : 0;
    }

    public String getFormattedTotalSpent() {
        return String.format("%.2f руб.", getTotalSpent());
    }

    public String getFormattedAverageOrder() {
        return String.format("%.2f руб.", getAverageOrderValue());
    }

    public String getFormattedDiscountPercent() {
        return String.format("%.1f%%", getDiscountPercent());
    }

    public boolean isCorporate() {
        return "CORPORATE".equals(getClientType());
    }

    public boolean isVip() {
        return "VIP".equals(getClientType());
    }

    public void updateStats(double orderAmount) {
        this.totalOrders++;
        this.totalOrdersProperty.set(this.totalOrders);

        this.totalSpent += orderAmount;
        this.totalSpentProperty.set(this.totalSpent);

        // Автоматическое обновление типа клиента
        if (this.totalOrders >= 10 || this.totalSpent >= 50000) {
            setClientType("VIP");
        } else if (this.totalOrders >= 5 || this.totalSpent >= 20000) {
            setClientType("REGULAR");
        }
    }

    public double getDiscountAmount(double amount) {
        return amount * (getDiscountPercent() / 100);
    }

    public double getPriceWithDiscount(double price) {
        return price - getDiscountAmount(price);
    }

    public String getFormattedRegistrationDate() {
        if (getRegistrationDate() == null) return "Не указано";
        return getRegistrationDate().toString();
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", getFullName(), getPhone());
    }
}