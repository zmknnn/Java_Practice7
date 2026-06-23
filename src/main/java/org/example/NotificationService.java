package org.example;

public interface NotificationService {

    void sendSuccessMessage(String productName);

    void sendOutOfStockMessage(String productName);

    void sendPaymentFailedMessage(String productName);
}