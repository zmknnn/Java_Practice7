package org.example;

public class OrderService {
    private final InventoryService inventoryService;
    private final PaymentGateway paymentGateway;
    private final NotificationService notificationService;

    public OrderService(InventoryService inventoryService,
                        PaymentGateway paymentGateway,
                        NotificationService notificationService) {
        this.inventoryService = inventoryService;
        this.paymentGateway = paymentGateway;
        this.notificationService = notificationService;
    }

    public boolean placeOrder(Order order) {

        if (!inventoryService.checkStock(order.getProductId(), order.getQuantity())) {
            notificationService.sendOutOfStockMessage(order.getProductName());
            return false;
        }

        if (!paymentGateway.processPayment(order.getAmount(), order.getCardDetails())) {
            notificationService.sendPaymentFailedMessage(order.getProductName());
            return false;
        }

        inventoryService.decreaseStock(order.getProductId(), order.getQuantity());
        notificationService.sendSuccessMessage(order.getProductName());
        return true;
    }

    public static double calculateDeliveryCost(double amount) {

        if (amount >= 5000) {
            return 0;
        } else if (amount >= 1000) {
            return 100;
        }

        return 200;
    }
}