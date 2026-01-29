package repairshop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import repairshop.model.Order;
import repairshop.model.Client;
import repairshop.dao.OrderDAO;
import repairshop.dao.ClientDAO;

public class OrderDialogController {
    @FXML private ComboBox<Client> clientCombo;
    @FXML private TextField deviceField;
    @FXML private TextArea problemArea;
    @FXML private DatePicker completionDatePicker;

    private OrderDAO orderDAO = new OrderDAO();
    private ClientDAO clientDAO = new ClientDAO();

    @FXML
    private void initialize() {
        loadClients();
    }

    private void loadClients() {
        clientCombo.getItems().addAll(clientDAO.getAllClients());
    }

    @FXML
    private void handleSave() {
        // Сохранение заказа
    }
}