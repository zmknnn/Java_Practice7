package org.example;

public class Order {

    private Long productId;
    private String productName;
    private int quantity;
    private double amount;
    private String cardDetails;

    public Order(Long productId,
                 String productName,
                 int quantity,
                 double amount,
                 String cardDetails) {

        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.amount = amount;
        this.cardDetails = cardDetails;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getAmount() {
        return amount;
    }

    public String getCardDetails() {
        return cardDetails;
    }
}
