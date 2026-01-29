package repairshop.service;

import repairshop.model.Order;
import repairshop.model.Client;

public class NotificationService {

    public void sendOrderStatusUpdate(Order order, Client client) {
        // Отправка SMS/Email о статусе заказа
    }

    public void sendPaymentReminder(Order order, Client client) {
        // Напоминание об оплате
    }

    public void sendPromotion(Client client, String message) {
        // Рассылка акций
    }
}