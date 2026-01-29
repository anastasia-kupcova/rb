package repairshop.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import repairshop.dao.UserDAO;
import repairshop.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;

public class AuthController {

    // Поля для login.fxml
    @FXML private TextField loginUsernameField;
    @FXML private PasswordField loginPasswordField;
    @FXML private Button loginButton;
    @FXML private Hyperlink registerLink;

    // Поля для register.fxml
    @FXML private TextField registerUsernameField;
    @FXML private PasswordField registerPasswordField;
    @FXML private PasswordField registerConfirmPasswordField;
    @FXML private TextField registerEmailField;
    @FXML private TextField registerFullNameField;
    @FXML private TextField registerPhoneField;
    @FXML private ComboBox<String> registerRoleCombo;
    @FXML private Button registerButton;
    @FXML private Hyperlink loginLink;

    private UserDAO userDAO = new UserDAO();
    private User currentUser;

    @FXML
    private void initialize() {
        // Инициализация только если ComboBox существует (только для register.fxml)
        if (registerRoleCombo != null) {
            registerRoleCombo.getItems().addAll("ADMIN", "MANAGER", "TECHNICIAN", "RECEPTIONIST");
            registerRoleCombo.setValue("RECEPTIONIST");
        }
    }

    @FXML
    private void handleLogin() {
        String username = loginUsernameField.getText().trim();
        String password = loginPasswordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Ошибка", "Пожалуйста, заполните все поля", Alert.AlertType.ERROR);
            return;
        }

        User user = userDAO.authenticate(username, password);

        if (user != null) {
            this.currentUser = user;
            showAlert("Успех", "Вход выполнен успешно!", Alert.AlertType.INFORMATION);
            openMainApplication();
        } else {
            showAlert("Ошибка", "Неверное имя пользователя или пароль", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleRegister() {
        if (registerRoleCombo == null) {
            return; // Не инициализировано для login.fxml
        }

        String username = registerUsernameField.getText().trim();
        String password = registerPasswordField.getText();
        String confirmPassword = registerConfirmPasswordField.getText();
        String email = registerEmailField.getText().trim();
        String fullName = registerFullNameField.getText().trim();
        String phone = registerPhoneField.getText().trim();
        String role = registerRoleCombo.getValue();

        // Валидация
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() ||
                fullName.isEmpty() || phone.isEmpty()) {
            showAlert("Ошибка", "Пожалуйста, заполните все обязательные поля", Alert.AlertType.ERROR);
            return;
        }

        if (!password.equals(confirmPassword)) {
            showAlert("Ошибка", "Пароли не совпадают", Alert.AlertType.ERROR);
            return;
        }

        if (password.length() < 6) {
            showAlert("Ошибка", "Пароль должен содержать минимум 6 символов", Alert.AlertType.ERROR);
            return;
        }

        if (!userDAO.isUsernameAvailable(username)) {
            showAlert("Ошибка", "Имя пользователя уже занято", Alert.AlertType.ERROR);
            return;
        }

        // Хеширование пароля
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        // Создание пользователя
        User newUser = new User(username, hashedPassword, email, fullName, role, phone);

        if (userDAO.createUser(newUser)) {
            showAlert("Успех", "Регистрация прошла успешно! Теперь вы можете войти.",
                    Alert.AlertType.INFORMATION);
            switchToLogin();
        } else {
            showAlert("Ошибка", "Ошибка при регистрации", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void switchToRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/register.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) registerLink.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Регистрация - ТехноСервис");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void switchToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) loginLink.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Вход - ТехноСервис");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void openMainApplication() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main.fxml"));
            Parent root = loader.load();

            // Передаем текущего пользователя в MainController
            MainController mainController = loader.getController();
            mainController.setCurrentUser(currentUser);

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1300, 800));
            stage.setTitle("ТехноСервис - Управление ремонтной мастерской");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public User getCurrentUser() {
        return currentUser;
    }
}