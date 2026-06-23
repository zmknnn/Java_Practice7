package org.example;

public interface InventoryService {

    boolean checkStock(Long productId, int quantity);

    void decreaseStock(Long productId, int quantity);
}