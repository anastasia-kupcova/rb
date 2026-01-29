package repairshop.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import javafx.geometry.Insets;
import repairshop.dao.EmployeeDAO;
import repairshop.model.Employee;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import java.io.IOException;

public class EmployeesController implements Initializable {

    @FXML private ListView<Employee> employeesList;
    @FXML private TextField searchField;

    @FXML private Label detailNameLabel;
    @FXML private Label detailPositionLabel;
    @FXML private Label detailHireDateLabel;
    @FXML private Label detailPhoneLabel;
    @FXML private Label detailEmailLabel;
    @FXML private Label detailHourlyRateLabel;
    @FXML private Label detailHoursWorkedLabel;
    @FXML private Label detailSalaryLabel;
    @FXML private Label detailSpecializationLabel;

    @FXML private Label totalEmployeesLabel;
    @FXML private Label activeEmployeesLabel;
    @FXML private Label onLeaveLabel;

    @FXML private VBox workScheduleBox;
    @FXML private VBox workStatsBox;

    private ObservableList<Employee> employees = FXCollections.observableArrayList();
    private EmployeeDAO employeeDAO = new EmployeeDAO();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadEmployees();
        setupStatistics();
        setupListSelectionListener();
        setupWorkSchedule();
    }

    private void loadEmployees() {
        employees.clear();
        employees.addAll(employeeDAO.getAllEmployees());
        employeesList.setItems(employees);

        employeesList.setCellFactory(listView -> new ListCell<Employee>() {
            @Override
            protected void updateItem(Employee employee, boolean empty) {
                super.updateItem(employee, empty);
                if (empty || employee == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(10);

                    VBox vbox = new VBox(2);
                    Label nameLabel = new Label(employee.getFullName());
                    nameLabel.setStyle("-fx-font-weight: bold;");
                    Label positionLabel = new Label(employee.getPositionDisplay());
                    positionLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
                    vbox.getChildren().addAll(nameLabel, positionLabel);

                    // Статус
                    Label statusLabel = new Label(employee.getStatusEmoji());
                    statusLabel.setStyle("-fx-font-size: 12px;");

                    hbox.getChildren().addAll(vbox, new Region(), statusLabel);
                    setGraphic(hbox);
                }
            }
        });
    }

    private void setupStatistics() {
        int total = employeeDAO.getEmployeeCount();
        int active = employeeDAO.getActiveTechniciansCount();

        // Используем фиксированные значения для демонстрации
        int onLeave = 1;

        totalEmployeesLabel.setText(String.valueOf(total));
        activeEmployeesLabel.setText(String.valueOf(active));
        onLeaveLabel.setText(String.valueOf(onLeave));
    }

    private void setupListSelectionListener() {
        employeesList.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        showEmployeeDetails(newValue);
                        updateWorkStats(newValue);
                    }
                }
        );
    }

    private void showEmployeeDetails(Employee employee) {
        detailNameLabel.setText(employee.getFullName());
        detailPositionLabel.setText(employee.getPositionDisplay());
        detailHireDateLabel.setText(employee.getFormattedHireDate());
        detailPhoneLabel.setText(employee.getPhone());
        detailEmailLabel.setText(employee.getEmail());
        detailHourlyRateLabel.setText(employee.getFormattedHourlyRate());
        detailHoursWorkedLabel.setText(String.format("%.1f часов", employee.getHoursWorked()));
        detailSalaryLabel.setText(employee.getFormattedSalary());
        detailSpecializationLabel.setText(employee.getSpecialization() != null ?
                employee.getSpecialization() : "Не указана");
    }

    private void setupWorkSchedule() {
        workScheduleBox.getChildren().clear();

        // Для демонстрации
        String[][] schedule = {
                {"Смирнов А.", "9:00 - 18:00"},
                {"Козлова И.", "10:00 - 19:00"},
                {"Волков Д.", "8:00 - 17:00"}
        };

        for (String[] entry : schedule) {
            HBox row = new HBox();
            row.setSpacing(10);

            Label nameLabel = new Label(entry[0]);
            nameLabel.setStyle("-fx-font-weight: bold;");

            Label timeLabel = new Label(entry[1]);

            row.getChildren().addAll(nameLabel, new Region(), timeLabel);
            workScheduleBox.getChildren().add(row);
        }
    }

    private void updateWorkStats(Employee employee) {
        workStatsBox.getChildren().clear();

        // Статистика работы (для демонстрации)
        String[][] stats = {
                {"Выполнено за месяц", "24 заказа"},
                {"Рейтинг", "4.8/5"},
                {"Текущие задачи", "3 активных"}
        };

        for (String[] stat : stats) {
            VBox statBox = new VBox(5);
            statBox.setStyle("-fx-background-color: white; -fx-border-color: #ddd; " +
                    "-fx-border-radius: 5; -fx-padding: 10;");

            Label titleLabel = new Label(stat[0]);
            titleLabel.setStyle("-fx-font-weight: bold;");

            Label valueLabel = new Label(stat[1]);
            valueLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            statBox.getChildren().addAll(titleLabel, valueLabel);
            workStatsBox.getChildren().add(statBox);
        }
    }

    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadEmployees();
        } else {
            employees.clear();
            employees.addAll(employeeDAO.searchEmployees(searchTerm));
        }
    }

    @FXML
    private void handleAddEmployee() {
        showEmployeeDialog(null);
    }

    @FXML
    private void handleEditEmployee() {
        Employee selected = employeesList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showEmployeeDialog(selected);
        } else {
            showAlert("Выберите сотрудника для редактирования", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleWorkReport() {
        Employee selected = employeesList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showAlert("Отчет по работе: " + selected.getFullName(), Alert.AlertType.INFORMATION);
        } else {
            showAlert("Выберите сотрудника для создания отчета", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleSalaryCalculation() {
        Employee selected = employeesList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showAlert("Расчет зарплаты: " + selected.getFullName(), Alert.AlertType.INFORMATION);
        } else {
            showAlert("Выберите сотрудника для расчета зарплаты", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleDismissEmployee() {
        Employee selected = employeesList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Подтверждение");
            confirm.setHeaderText("Увольнение сотрудника");
            confirm.setContentText("Вы уверены, что хотите уволить " + selected.getFullName() + "?");

            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                if (employeeDAO.deleteEmployee(selected.getId())) {
                    loadEmployees();
                    showAlert("Сотрудник уволен", Alert.AlertType.INFORMATION);
                } else {
                    showAlert("Ошибка при увольнении сотрудника", Alert.AlertType.ERROR);
                }
            }
        } else {
            showAlert("Выберите сотрудника для увольнения", Alert.AlertType.WARNING);
        }
    }

    private void showEmployeeDialog(Employee employee) {
        try {
            // Загружаем диалог из FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/repairshop/view/dialog/employee_dialog.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle(employee == null ? "Добавить сотрудника" : "Редактировать сотрудника");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(employeesList.getScene().getWindow());

            Scene scene = new Scene(loader.load());
            dialogStage.setScene(scene);

            // Получаем контроллер диалога
            Object controller = loader.getController();

            // Проверяем тип контроллера и устанавливаем данные
            if (controller instanceof repairshop.controller.dialogs.EmployeeDialogController) {
                repairshop.controller.dialogs.EmployeeDialogController dialogController =
                        (repairshop.controller.dialogs.EmployeeDialogController) controller;
                dialogController.setDialogStage(dialogStage);
                dialogController.setEmployee(employee);

                dialogStage.showAndWait();

                if (dialogController.isOkClicked()) {
                    Employee updatedEmployee = dialogController.getEmployee();
                    boolean success;

                    if (employee == null) {
                        // Для демонстрации создаем через updateEmployee
                        // В реальном приложении должен быть метод createEmployee
                        success = createEmployee(updatedEmployee);
                    } else {
                        // Редактирование
                        updatedEmployee.setId(employee.getId());
                        success = employeeDAO.updateEmployee(updatedEmployee);
                    }

                    if (success) {
                        loadEmployees();
                        showAlert("Сотрудник сохранен", Alert.AlertType.INFORMATION);
                    } else {
                        showAlert("Ошибка при сохранении сотрудника", Alert.AlertType.ERROR);
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка при открытии диалога: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // Временный метод для создания сотрудника
    private boolean createEmployee(Employee employee) {
        // Временная реализация - в реальном приложении будет в DAO
        System.out.println("Создание сотрудника: " + employee.getFullName());
        // Для демонстрации просто добавляем в список
        employee.setId(employees.size() + 1000);
        employees.add(employee);
        return true;
    }

    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}