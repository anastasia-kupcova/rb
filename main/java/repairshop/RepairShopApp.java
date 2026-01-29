package repairshop;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;

public class RepairShopApp extends Application {

    // Модели данных
    public static class Order {
        private int id;
        private String clientName;
        private String device;
        private String problem;
        private LocalDate acceptanceDate;
        private LocalDate completionDate;
        private String status;
        private double cost;

        public Order(int id, String clientName, String device, String problem,
                     LocalDate acceptanceDate, String status, double cost) {
            this.id = id;
            this.clientName = clientName;
            this.device = device;
            this.problem = problem;
            this.acceptanceDate = acceptanceDate;
            this.status = status;
            this.cost = cost;
        }

        // Геттеры и сеттеры
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getClientName() { return clientName; }
        public void setClientName(String clientName) { this.clientName = clientName; }
        public String getDevice() { return device; }
        public void setDevice(String device) { this.device = device; }
        public String getProblem() { return problem; }
        public void setProblem(String problem) { this.problem = problem; }
        public LocalDate getAcceptanceDate() { return acceptanceDate; }
        public void setAcceptanceDate(LocalDate acceptanceDate) { this.acceptanceDate = acceptanceDate; }
        public LocalDate getCompletionDate() { return completionDate; }
        public void setCompletionDate(LocalDate completionDate) { this.completionDate = completionDate; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public double getCost() { return cost; }
        public void setCost(double cost) { this.cost = cost; }
    }

    public static class SparePart {
        private int id;
        private String name;
        private String category;
        private int quantity;
        private double price;
        private String supplier;

        public SparePart(int id, String name, String category, int quantity, double price, String supplier) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.quantity = quantity;
            this.price = price;
            this.supplier = supplier;
        }

        // Геттеры и сеттеры
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
        public String getSupplier() { return supplier; }
        public void setSupplier(String supplier) { this.supplier = supplier; }
    }

    public static class Employee {
        private int id;
        private String name;
        private String position;
        private String phone;
        private double salary;

        public Employee(int id, String name, String position, String phone, double salary) {
            this.id = id;
            this.name = name;
            this.position = position;
            this.phone = phone;
            this.salary = salary;
        }

        // Геттеры и сеттеры
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPosition() { return position; }
        public void setPosition(String position) { this.position = position; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public double getSalary() { return salary; }
        public void setSalary(double salary) { this.salary = salary; }
    }

    // Основные UI компоненты
    private TabPane mainTabPane;
    private TableView<Order> ordersTable;
    private TableView<SparePart> partsTable;
    private TableView<Employee> employeesTable;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Управление ремонтной мастерской");

        // Главный контейнер
        BorderPane root = new BorderPane();

        // Верхняя панель с заголовком и кнопками
        root.setTop(createTopPanel());

        // Центральная область с вкладками
        mainTabPane = createMainTabPane();
        root.setCenter(mainTabPane);

        // Нижняя панель со статусом
        root.setBottom(createBottomPanel());

        // Настройка сцены
        Scene scene = new Scene(root, 1200, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createTopPanel() {
        HBox topPanel = new HBox();
        topPanel.setPadding(new Insets(15, 20, 15, 20));
        topPanel.setSpacing(20);
        topPanel.setStyle("-fx-background-color: #2c3e50;");

        // Заголовок
        Label titleLabel = new Label("Ремонтная мастерская \"ТехноСервис\"");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        // Кнопки быстрого доступа
        Button newOrderBtn = new Button("Новый заказ");
        newOrderBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");

        Button reportBtn = new Button("Отчеты");
        reportBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");

        Button statisticsBtn = new Button("Статистика");
        statisticsBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20;");

        HBox buttonBox = new HBox(10, newOrderBtn, reportBtn, statisticsBtn);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        HBox.setHgrow(titleLabel, Priority.ALWAYS);
        topPanel.getChildren().addAll(titleLabel, buttonBox);

        return topPanel;
    }

    private TabPane createMainTabPane() {
        TabPane tabPane = new TabPane();

        // Вкладка заказов
        Tab ordersTab = new Tab("Заказы на ремонт");
        ordersTab.setContent(createOrdersTab());
        ordersTab.setClosable(false);

        // Вкладка запчастей
        Tab partsTab = new Tab("Склад запчастей");
        partsTab.setContent(createPartsTab());
        partsTab.setClosable(false);

        // Вкладка сотрудников
        Tab employeesTab = new Tab("Сотрудники");
        employeesTab.setContent(createEmployeesTab());
        employeesTab.setClosable(false);

        // Вкладка клиентов
        Tab clientsTab = new Tab("Клиенты");
        clientsTab.setContent(createClientsTab());
        clientsTab.setClosable(false);

        // Вкладка статистики
        Tab statisticsTab = new Tab("Статистика");
        statisticsTab.setContent(createStatisticsTab());
        statisticsTab.setClosable(false);

        tabPane.getTabs().addAll(ordersTab, partsTab, employeesTab, clientsTab, statisticsTab);
        return tabPane;
    }

    private VBox createOrdersTab() {
        VBox ordersTabContent = new VBox(20);
        ordersTabContent.setPadding(new Insets(20));

        // Панель поиска и фильтрации
        HBox searchPanel = new HBox(10);
        searchPanel.setAlignment(Pos.CENTER_LEFT);

        Label searchLabel = new Label("Поиск заказа:");
        TextField searchField = new TextField();
        searchField.setPromptText("ID, клиент, устройство...");
        searchField.setPrefWidth(300);

        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("Все", "Принят", "В работе", "Ожидает запчасти", "Готов", "Выдан");
        statusFilter.setValue("Все");

        Button searchBtn = new Button("Найти");
        searchBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        searchPanel.getChildren().addAll(searchLabel, searchField, new Label("Статус:"), statusFilter, searchBtn);

        // Кнопки управления заказами
        HBox controlPanel = new HBox(10);

        Button addOrderBtn = new Button("Добавить заказ");
        addOrderBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        Button editOrderBtn = new Button("Редактировать");
        editOrderBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");

        Button deleteOrderBtn = new Button("Удалить");
        deleteOrderBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

        Button changeStatusBtn = new Button("Изменить статус");
        changeStatusBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white;");

        controlPanel.getChildren().addAll(addOrderBtn, editOrderBtn, deleteOrderBtn, changeStatusBtn);

        // Таблица заказов
        ordersTable = new TableView<>();

        TableColumn<Order, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<Order, String> clientCol = new TableColumn<>("Клиент");
        clientCol.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        clientCol.setPrefWidth(150);

        TableColumn<Order, String> deviceCol = new TableColumn<>("Устройство");
        deviceCol.setCellValueFactory(new PropertyValueFactory<>("device"));
        deviceCol.setPrefWidth(150);

        TableColumn<Order, String> problemCol = new TableColumn<>("Неисправность");
        problemCol.setCellValueFactory(new PropertyValueFactory<>("problem"));
        problemCol.setPrefWidth(200);

        TableColumn<Order, LocalDate> dateCol = new TableColumn<>("Дата приема");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("acceptanceDate"));
        dateCol.setPrefWidth(100);

        TableColumn<Order, String> statusCol = new TableColumn<>("Статус");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);

        TableColumn<Order, Double> costCol = new TableColumn<>("Стоимость");
        costCol.setCellValueFactory(new PropertyValueFactory<>("cost"));
        costCol.setPrefWidth(100);

        ordersTable.getColumns().addAll(idCol, clientCol, deviceCol, problemCol, dateCol, statusCol, costCol);

        // Добавление тестовых данных
        ObservableList<Order> ordersData = FXCollections.observableArrayList(
                new Order(1, "Иванов И.И.", "Ноутбук ASUS", "Не включается",
                        LocalDate.of(2024, 1, 10), "В работе", 5000),
                new Order(2, "Петров П.П.", "Смартфон Samsung", "Разбит экран",
                        LocalDate.of(2024, 1, 12), "Ожидает запчасти", 3500),
                new Order(3, "Сидоров С.С.", "Планшет Apple", "Не заряжается",
                        LocalDate.of(2024, 1, 15), "Готов", 2800),
                new Order(4, "Кузнецова А.В.", "Монитор LG", "Нет изображения",
                        LocalDate.of(2024, 1, 18), "Принят", 4200)
        );
        ordersTable.setItems(ordersData);

        // Панель деталей заказа
        VBox detailsPanel = new VBox(10);
        detailsPanel.setPadding(new Insets(15));
        detailsPanel.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-border-radius: 5;");

        Label detailsLabel = new Label("Детали заказа:");
        detailsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        TextArea detailsArea = new TextArea();
        detailsArea.setPrefHeight(100);
        detailsArea.setEditable(false);
        detailsArea.setText("Выберите заказ для просмотра деталей...");

        detailsPanel.getChildren().addAll(detailsLabel, detailsArea);

        ordersTabContent.getChildren().addAll(searchPanel, controlPanel, ordersTable, detailsPanel);
        VBox.setVgrow(ordersTable, Priority.ALWAYS);

        return ordersTabContent;
    }

    private VBox createPartsTab() {
        VBox partsTabContent = new VBox(20);
        partsTabContent.setPadding(new Insets(20));

        // Панель управления запчастями
        HBox controlPanel = new HBox(10);

        Button addPartBtn = new Button("Добавить запчасть");
        addPartBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        Button editPartBtn = new Button("Редактировать");
        editPartBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");

        Button deletePartBtn = new Button("Удалить");
        deletePartBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

        Button orderPartBtn = new Button("Заказать у поставщика");
        orderPartBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        controlPanel.getChildren().addAll(addPartBtn, editPartBtn, deletePartBtn, orderPartBtn);

        // Форма для добавления/редактирования запчастей
        GridPane formPanel = new GridPane();
        formPanel.setHgap(10);
        formPanel.setVgap(10);
        formPanel.setPadding(new Insets(15));
        formPanel.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-border-radius: 5;");

        formPanel.add(new Label("Название:"), 0, 0);
        TextField nameField = new TextField();
        formPanel.add(nameField, 1, 0);

        formPanel.add(new Label("Категория:"), 0, 1);
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Экраны", "Батареи", "Корпуса", "Платы", "Разъемы", "Другое");
        formPanel.add(categoryCombo, 1, 1);

        formPanel.add(new Label("Количество:"), 0, 2);
        TextField quantityField = new TextField();
        formPanel.add(quantityField, 1, 2);

        formPanel.add(new Label("Цена:"), 0, 3);
        TextField priceField = new TextField();
        formPanel.add(priceField, 1, 3);

        formPanel.add(new Label("Поставщик:"), 0, 4);
        TextField supplierField = new TextField();
        formPanel.add(supplierField, 1, 4);

        Button savePartBtn = new Button("Сохранить");
        savePartBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        formPanel.add(savePartBtn, 1, 5);

        // Таблица запчастей
        partsTable = new TableView<>();

        TableColumn<SparePart, Integer> partIdCol = new TableColumn<>("ID");
        partIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<SparePart, String> partNameCol = new TableColumn<>("Название");
        partNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<SparePart, String> categoryCol = new TableColumn<>("Категория");
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<SparePart, Integer> quantityCol = new TableColumn<>("Количество");
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<SparePart, Double> partPriceCol = new TableColumn<>("Цена");
        partPriceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<SparePart, String> supplierCol = new TableColumn<>("Поставщик");
        supplierCol.setCellValueFactory(new PropertyValueFactory<>("supplier"));

        partsTable.getColumns().addAll(partIdCol, partNameCol, categoryCol, quantityCol, partPriceCol, supplierCol);

        // Тестовые данные
        ObservableList<SparePart> partsData = FXCollections.observableArrayList(
                new SparePart(1, "Экран iPhone 12", "Экраны", 5, 8000, "AppleParts"),
                new SparePart(2, "Батарея Samsung A51", "Батареи", 12, 1500, "BatteryPro"),
                new SparePart(3, "Корпус ноутбука ASUS", "Корпуса", 3, 2500, "CaseMaster"),
                new SparePart(4, "Материнская плата Dell", "Платы", 2, 12000, "BoardSupply")
        );
        partsTable.setItems(partsData);

        // Панель поиска
        HBox searchPanel = new HBox(10);
        searchPanel.setAlignment(Pos.CENTER_LEFT);

        TextField partSearchField = new TextField();
        partSearchField.setPromptText("Поиск запчастей...");
        partSearchField.setPrefWidth(300);

        Button searchPartBtn = new Button("Найти");
        searchPartBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        searchPanel.getChildren().addAll(new Label("Поиск:"), partSearchField, searchPartBtn);

        partsTabContent.getChildren().addAll(controlPanel, formPanel, searchPanel, partsTable);
        VBox.setVgrow(partsTable, Priority.ALWAYS);

        return partsTabContent;
    }

    private VBox createEmployeesTab() {
        VBox employeesTabContent = new VBox(20);
        employeesTabContent.setPadding(new Insets(20));

        // Панель управления сотрудниками
        HBox controlPanel = new HBox(10);

        Button addEmployeeBtn = new Button("Добавить сотрудника");
        addEmployeeBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        Button editEmployeeBtn = new Button("Редактировать");
        editEmployeeBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");

        Button deleteEmployeeBtn = new Button("Удалить");
        deleteEmployeeBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

        Button salaryReportBtn = new Button("Расчет зарплаты");
        salaryReportBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white;");

        controlPanel.getChildren().addAll(addEmployeeBtn, editEmployeeBtn, deleteEmployeeBtn, salaryReportBtn);

        // Таблица сотрудников
        employeesTable = new TableView<>();

        TableColumn<Employee, Integer> empIdCol = new TableColumn<>("ID");
        empIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Employee, String> empNameCol = new TableColumn<>("ФИО");
        empNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Employee, String> positionCol = new TableColumn<>("Должность");
        positionCol.setCellValueFactory(new PropertyValueFactory<>("position"));

        TableColumn<Employee, String> phoneCol = new TableColumn<>("Телефон");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Employee, Double> salaryCol = new TableColumn<>("Зарплата");
        salaryCol.setCellValueFactory(new PropertyValueFactory<>("salary"));

        employeesTable.getColumns().addAll(empIdCol, empNameCol, positionCol, phoneCol, salaryCol);

        // Тестовые данные
        ObservableList<Employee> employeesData = FXCollections.observableArrayList(
                new Employee(1, "Смирнов А.В.", "Мастер-ремонтник", "+7-912-345-67-89", 45000),
                new Employee(2, "Козлова И.П.", "Администратор", "+7-923-456-78-90", 35000),
                new Employee(3, "Волков Д.С.", "Мастер по пайке", "+7-934-567-89-01", 50000),
                new Employee(4, "Орлова М.К.", "Приемщик заказов", "+7-945-678-90-12", 32000)
        );
        employeesTable.setItems(employeesData);

        // Панель информации о сотруднике
        GridPane infoPanel = new GridPane();
        infoPanel.setHgap(10);
        infoPanel.setVgap(10);
        infoPanel.setPadding(new Insets(15));
        infoPanel.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-border-radius: 5;");

        Label infoLabel = new Label("Информация о сотруднике:");
        infoLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        infoPanel.add(infoLabel, 0, 0, 2, 1);

        Label currentTasksLabel = new Label("Текущие задачи: 3");
        infoPanel.add(currentTasksLabel, 0, 1);

        Label completedOrdersLabel = new Label("Выполнено за месяц: 15");
        infoPanel.add(completedOrdersLabel, 1, 1);

        Label ratingLabel = new Label("Рейтинг: 4.8/5");
        ratingLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        infoPanel.add(ratingLabel, 0, 2);

        employeesTabContent.getChildren().addAll(controlPanel, employeesTable, infoPanel);
        VBox.setVgrow(employeesTable, Priority.ALWAYS);

        return employeesTabContent;
    }

    private VBox createClientsTab() {
        VBox clientsTabContent = new VBox(20);
        clientsTabContent.setPadding(new Insets(20));

        // Панель управления клиентами
        HBox controlPanel = new HBox(10);

        Button addClientBtn = new Button("Добавить клиента");
        addClientBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        Button editClientBtn = new Button("Редактировать");
        editClientBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");

        Button deleteClientBtn = new Button("Удалить");
        deleteClientBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

        Button sendNotificationBtn = new Button("Отправить уведомление");
        sendNotificationBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        controlPanel.getChildren().addAll(addClientBtn, editClientBtn, deleteClientBtn, sendNotificationBtn);

        // Форма для клиентов
        GridPane clientForm = new GridPane();
        clientForm.setHgap(10);
        clientForm.setVgap(10);
        clientForm.setPadding(new Insets(15));
        clientForm.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-border-radius: 5;");

        clientForm.add(new Label("ФИО:"), 0, 0);
        TextField clientNameField = new TextField();
        clientForm.add(clientNameField, 1, 0);

        clientForm.add(new Label("Телефон:"), 0, 1);
        TextField clientPhoneField = new TextField();
        clientForm.add(clientPhoneField, 1, 1);

        clientForm.add(new Label("Email:"), 0, 2);
        TextField clientEmailField = new TextField();
        clientForm.add(clientEmailField, 1, 2);

        clientForm.add(new Label("Адрес:"), 0, 3);
        TextField clientAddressField = new TextField();
        clientForm.add(clientAddressField, 1, 3);

        Button saveClientBtn = new Button("Сохранить клиента");
        saveClientBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        clientForm.add(saveClientBtn, 1, 4);

        // Таблица клиентов
        TableView<Object> clientsTable = new TableView<>();

        TableColumn<Object, Integer> clientIdCol = new TableColumn<>("ID");
        clientIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Object, String> clientNameCol = new TableColumn<>("ФИО");
        clientNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Object, String> clientPhoneCol = new TableColumn<>("Телефон");
        clientPhoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Object, String> clientEmailCol = new TableColumn<>("Email");
        clientEmailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Object, Integer> ordersCountCol = new TableColumn<>("Заказов");
        ordersCountCol.setCellValueFactory(new PropertyValueFactory<>("ordersCount"));

        clientsTable.getColumns().addAll(clientIdCol, clientNameCol, clientPhoneCol, clientEmailCol, ordersCountCol);

        clientsTabContent.getChildren().addAll(controlPanel, clientForm, clientsTable);
        VBox.setVgrow(clientsTable, Priority.ALWAYS);

        return clientsTabContent;
    }

    private VBox createStatisticsTab() {
        VBox statisticsTabContent = new VBox(20);
        statisticsTabContent.setPadding(new Insets(20));

        Label statsTitle = new Label("Статистика мастерской");
        statsTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Панель с основными показателями
        GridPane metricsPanel = new GridPane();
        metricsPanel.setHgap(20);
        metricsPanel.setVgap(15);
        metricsPanel.setPadding(new Insets(20));
        metricsPanel.setStyle("-fx-border-color: #3498db; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-color: #f8f9fa;");

        // Создаем метрики
        String[] metrics = {
                "Всего заказов", "45",
                "В работе", "12",
                "Завершено", "28",
                "Ожидает запчастей", "5",
                "Общая выручка", "145,200 руб",
                "Средний чек", "3,227 руб",
                "Запчастей на складе", "156",
                "Сотрудников", "8"
        };

        for (int i = 0; i < metrics.length; i += 2) {
            Label metricLabel = new Label(metrics[i]);
            metricLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

            Label valueLabel = new Label(metrics[i + 1]);
            valueLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

            int row = i / 2;
            metricsPanel.add(metricLabel, 0, row);
            metricsPanel.add(valueLabel, 1, row);
        }

        // Панель графиков (заглушка)
        VBox chartsPanel = new VBox(10);
        chartsPanel.setPadding(new Insets(15));
        chartsPanel.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-border-radius: 5;");

        Label chartsLabel = new Label("Графики и отчеты:");
        chartsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        HBox chartButtons = new HBox(10);
        Button dailyReportBtn = new Button("Ежедневный отчет");
        dailyReportBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        Button monthlyReportBtn = new Button("Месячный отчет");
        monthlyReportBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white;");

        Button popularPartsBtn = new Button("Популярные запчасти");
        popularPartsBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");

        chartButtons.getChildren().addAll(dailyReportBtn, monthlyReportBtn, popularPartsBtn);

        // Область для графика (заглушка)
        Pane chartArea = new Pane();
        chartArea.setPrefHeight(200);
        chartArea.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7;");

        Label chartPlaceholder = new Label("Здесь будет график статистики");
        chartPlaceholder.setStyle("-fx-text-fill: #95a5a6;");
        chartArea.getChildren().add(chartPlaceholder);
        StackPane.setAlignment(chartPlaceholder, Pos.CENTER);

        chartsPanel.getChildren().addAll(chartsLabel, chartButtons, chartArea);

        statisticsTabContent.getChildren().addAll(statsTitle, metricsPanel, chartsPanel);

        return statisticsTabContent;
    }

    private HBox createBottomPanel() {
        HBox bottomPanel = new HBox();
        bottomPanel.setPadding(new Insets(10, 20, 10, 20));
        bottomPanel.setSpacing(20);
        bottomPanel.setStyle("-fx-background-color: #34495e;");

        Label statusLabel = new Label("Статус: Готов к работе");
        statusLabel.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold;");

        Label userLabel = new Label("Пользователь: Администратор");
        userLabel.setStyle("-fx-text-fill: white;");

        Label dateLabel = new Label("Дата: " + LocalDate.now().toString());
        dateLabel.setStyle("-fx-text-fill: white;");

        HBox.setHgrow(statusLabel, Priority.ALWAYS);
        bottomPanel.getChildren().addAll(statusLabel, userLabel, dateLabel);

        return bottomPanel;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
