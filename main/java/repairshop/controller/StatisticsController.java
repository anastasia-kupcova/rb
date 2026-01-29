package repairshop.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import repairshop.dao.StatisticsDAO;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.time.LocalDate;
import java.util.Map;
import java.util.ResourceBundle;

public class StatisticsController implements Initializable {

    @FXML private ComboBox<String> periodCombo;

    @FXML private Label revenueLabel;
    @FXML private Label ordersLabel;
    @FXML private Label returnsLabel;
    @FXML private Label avgCheckLabel;
    @FXML private Label profitLabel;
    @FXML private Label partsCostLabel;
    @FXML private Label salaryLabel;
    @FXML private Label repairTimeLabel;

    @FXML private BarChart<String, Number> revenueChart;
    @FXML private PieChart deviceTypeChart;

    @FXML private TableView<Map.Entry<String, Integer>> topEmployeesTable;
    @FXML private TableColumn<Map.Entry<String, Integer>, String> employeeColumn;
    @FXML private TableColumn<Map.Entry<String, Integer>, Number> ordersColumn;
    @FXML private TableColumn<Map.Entry<String, Integer>, Number> revenueColumn;
    @FXML private TableColumn<Map.Entry<String, Integer>, String> ratingColumn;

    @FXML private TableView<Map.Entry<String, Integer>> popularPartsTable;
    @FXML private TableColumn<Map.Entry<String, Integer>, String> partColumn;
    @FXML private TableColumn<Map.Entry<String, Integer>, Number> usedColumn;
    @FXML private TableColumn<Map.Entry<String, Integer>, Number> turnoverColumn;
    @FXML private TableColumn<Map.Entry<String, Integer>, Number> stockColumn;

    @FXML private VBox reportsBox;

    private StatisticsDAO statisticsDAO = new StatisticsDAO();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupPeriodCombo();
        setupCharts();
        setupTables();
        loadStatistics();
        loadCharts();
        loadTables();
    }

    private void setupPeriodCombo() {
        periodCombo.getItems().addAll(
                "Январь 2024", "Декабрь 2023", "Ноябрь 2023",
                "Октябрь 2023", "Сентябрь 2023"
        );
        periodCombo.setValue("Январь 2024");

        periodCombo.setOnAction(e -> {
            loadStatistics();
            loadCharts();
        });
    }

    private void setupCharts() {
        // Настройка графика выручки
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Недели");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Выручка, тыс. руб.");

        revenueChart.setTitle("Динамика выручки по неделям");
        revenueChart.setLegendVisible(true);

        // Настройка круговой диаграммы
        deviceTypeChart.setTitle("Распределение заказов по типам устройств");
        deviceTypeChart.setLabelsVisible(true);
    }

    private void setupTables() {
        employeeColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getKey()));
        ordersColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getValue()));

        partColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getKey()));
        usedColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getValue()));

        // Для демонстрации добавляем заглушки для остальных колонок
        revenueColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(0));
        ratingColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty("4.5"));

        turnoverColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(0));
        stockColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(10));
    }

    private void loadStatistics() {
        Map<String, Object> stats = statisticsDAO.getDashboardStatistics();

        revenueLabel.setText(String.format("%.2f ₽", (double) stats.get("monthlyRevenue")));
        ordersLabel.setText(String.valueOf(stats.get("totalOrders")));
        returnsLabel.setText("3"); // Для демонстрации
        avgCheckLabel.setText(String.format("%.2f ₽", (double) stats.get("averageOrderValue")));
        profitLabel.setText(String.format("%.2f ₽", (double) stats.get("monthlyProfit")));

        // Расчеты для демонстрации
        double revenue = (double) stats.get("monthlyRevenue");
        double partsCost = revenue * 0.35; // 35% от выручки
        double salary = revenue * 0.25; // 25% от выручки

        partsCostLabel.setText(String.format("%.2f ₽", partsCost));
        salaryLabel.setText(String.format("%.2f ₽", salary));
        repairTimeLabel.setText("2.3 дня");
    }

    private void loadCharts() {
        // Данные для графика выручки
        XYChart.Series<String, Number> currentSeries = new XYChart.Series<>();
        currentSeries.setName("Январь 2024");
        currentSeries.getData().add(new XYChart.Data<>("Неделя 1", 58.2));
        currentSeries.getData().add(new XYChart.Data<>("Неделя 2", 62.5));
        currentSeries.getData().add(new XYChart.Data<>("Неделя 3", 71.3));
        currentSeries.getData().add(new XYChart.Data<>("Неделя 4", 53.8));

        XYChart.Series<String, Number> previousSeries = new XYChart.Series<>();
        previousSeries.setName("Декабрь 2023");
        previousSeries.getData().add(new XYChart.Data<>("Неделя 1", 52.1));
        previousSeries.getData().add(new XYChart.Data<>("Неделя 2", 55.7));
        previousSeries.getData().add(new XYChart.Data<>("Неделя 3", 63.8));
        previousSeries.getData().add(new XYChart.Data<>("Неделя 4", 49.2));

        revenueChart.getData().clear();
        revenueChart.getData().addAll(currentSeries, previousSeries);

        // Данные для круговой диаграммы
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                new PieChart.Data("Смартфоны", 45),
                new PieChart.Data("Ноутбуки", 25),
                new PieChart.Data("Планшеты", 15),
                new PieChart.Data("Мониторы", 8),
                new PieChart.Data("Другое", 7)
        );

        deviceTypeChart.setData(pieChartData);
    }

    private void loadTables() {
        // Топ сотрудников
        Map<String, Integer> topEmployees = statisticsDAO.getTopTechnicians(5);
        ObservableList<Map.Entry<String, Integer>> employeesData =
                FXCollections.observableArrayList(topEmployees.entrySet());
        topEmployeesTable.setItems(employeesData);

        // Популярные запчасти
        Map<String, Integer> popularParts = statisticsDAO.getPopularParts(5);
        ObservableList<Map.Entry<String, Integer>> partsData =
                FXCollections.observableArrayList(popularParts.entrySet());
        popularPartsTable.setItems(partsData);
    }

    @FXML
    private void handleGenerateReport() {
        String period = periodCombo.getValue();
        System.out.println("Формирование отчета за: " + period);

        // Здесь будет логика формирования отчета
        showAlert("Отчет за " + period + " сформирован успешно");
    }

    @FXML
    private void handleDailyReport() {
        System.out.println("Ежедневный отчет...");
    }

    @FXML
    private void handleMonthlyReport() {
        System.out.println("Месячный отчет...");
    }

    @FXML
    private void handleFinancialReport() {
        System.out.println("Финансовый отчет...");
    }

    @FXML
    private void handleRepairReport() {
        System.out.println("Отчет по ремонтам...");
    }

    @FXML
    private void handleInventoryReport() {
        System.out.println("Отчет по складу...");
    }

    @FXML
    private void handlePrintAllReports() {
        System.out.println("Печать всех отчетов...");
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}