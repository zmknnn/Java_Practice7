

import org.assertj.core.api.SoftAssertions;
import org.example.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;                    // ← ОСЬ ЦЕ ВАЖЛИВО!
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private InventoryService inventoryService;

    @Mock
    private PaymentGateway paymentGateway;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private OrderService orderService;

    private Order validOrder;

    @BeforeEach
    void setUp() {
        validOrder = new Order(1L, "Laptop", 2, 1500.0, "1234567890123456");
    }

//1

    @Test
    void shouldPlaceOrderSuccessfully() {
        when(inventoryService.checkStock(1L, 2)).thenReturn(true);
        when(paymentGateway.processPayment(1500.0, "1234567890123456")).thenReturn(true);

        boolean result = orderService.placeOrder(validOrder);

        assertThat(result).isTrue();
        verify(inventoryService).decreaseStock(1L, 2);
        verify(notificationService).sendSuccessMessage("Laptop");
    }

    @Test
    void shouldFailWhenStockNotAvailable() {
        when(inventoryService.checkStock(anyLong(), anyInt())).thenReturn(false);

        boolean result = orderService.placeOrder(validOrder);

        assertThat(result).isFalse();
        verify(notificationService).sendOutOfStockMessage("Laptop");
        verify(paymentGateway, never()).processPayment(anyDouble(), anyString());
    }

    @Test
    void shouldFailWhenPaymentFails() {
        when(inventoryService.checkStock(anyLong(), anyInt())).thenReturn(true);
        when(paymentGateway.processPayment(anyDouble(), anyString())).thenReturn(false);

        boolean result = orderService.placeOrder(validOrder);

        assertThat(result).isFalse();
        verify(notificationService).sendPaymentFailedMessage("Laptop");
        verify(inventoryService, never()).decreaseStock(anyLong(), anyInt());
    }

//2

    @Test
    void shouldSendSuccessMessageExactlyOnce() {
        when(inventoryService.checkStock(anyLong(), anyInt())).thenReturn(true);
        when(paymentGateway.processPayment(anyDouble(), anyString())).thenReturn(true);

        orderService.placeOrder(validOrder);

        verify(notificationService, times(1)).sendSuccessMessage("Laptop");
    }

    @Test
    void shouldNeverSendSuccessMessageWhenPaymentFails() {
        when(inventoryService.checkStock(anyLong(), anyInt())).thenReturn(true);
        when(paymentGateway.processPayment(anyDouble(), anyString())).thenReturn(false);

        orderService.placeOrder(validOrder);

        verify(notificationService, never()).sendSuccessMessage(anyString());
        verify(inventoryService, never()).decreaseStock(anyLong(), anyInt());
    }

    @Test
    void shouldSendOutOfStockMessageExactlyOnce() {
        when(inventoryService.checkStock(anyLong(), anyInt())).thenReturn(false);

        orderService.placeOrder(validOrder);

        verify(notificationService, times(1)).sendOutOfStockMessage("Laptop");
    }

//3

    @Test
    void shouldValidateOrderWithSoftAssertions() {
        Order order = new Order(5L, "Monitor", 3, 750.0, "9876543210987654");

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(order.getProductId()).isEqualTo(5L);
        softly.assertThat(order.getProductName()).isEqualTo("Monitor");
        softly.assertThat(order.getQuantity()).isGreaterThan(0);
        softly.assertThat(order.getAmount()).isPositive();
        softly.assertThat(order.getCardDetails()).hasSize(16);
        softly.assertAll();
    }

//4

    @Test
    void shouldCheckListSizeAndOrder() {
        List<Order> orders = Arrays.asList(
                new Order(1L, "Laptop", 1, 1000.0, "1111111111111111"),
                new Order(2L, "Keyboard", 2, 200.0, "2222222222222222"),
                new Order(3L, "Mouse", 3, 300.0, "3333333333333333")
        );

        assertThat(orders)
                .hasSize(3)
                .extracting(Order::getProductName)
                .containsExactly("Laptop", "Keyboard", "Mouse");
    }

    @Test
    void shouldFilterOrdersByQuantity() {
        List<Order> orders = Arrays.asList(
                new Order(1L, "Laptop", 1, 1000.0, "1111111111111111"),
                new Order(2L, "Keyboard", 5, 200.0, "2222222222222222"),
                new Order(3L, "Mouse", 3, 300.0, "3333333333333333")
        );

        assertThat(orders)
                .filteredOn(o -> o.getQuantity() >= 3)
                .extracting(Order::getProductName)
                .containsExactlyInAnyOrder("Keyboard", "Mouse");
    }

    @Test
    void shouldCheckMultipleFieldsWithTuple() {
        List<Order> orders = Arrays.asList(
                new Order(1L, "Laptop", 1, 1000.0, "1111111111111111"),
                new Order(2L, "Keyboard", 2, 200.0, "2222222222222222")
        );

        assertThat(orders)
                .extracting(Order::getProductName, Order::getQuantity, Order::getAmount)
                .contains(
                        tuple("Laptop", 1, 1000.0),
                        tuple("Keyboard", 2, 200.0)
                );
    }

    //5
   /* @Test
    void checkNormalDeliveryCost() {

        assertThat(OrderService.calculateDeliveryCost(6000))
                .isEqualTo(0);

        assertThat(OrderService.calculateDeliveryCost(2000))
                .isEqualTo(100);

        assertThat(OrderService.calculateDeliveryCost(500))
                .isEqualTo(200);
    }*/

   @Test
    void checkAllDeliveryCostCases() {

        assertThat(OrderService.calculateDeliveryCost(6000))
                .isEqualTo(0);

        assertThat(OrderService.calculateDeliveryCost(5000))
                .isEqualTo(100);

        assertThat(OrderService.calculateDeliveryCost(2000))
                .isEqualTo(100);

        assertThat(OrderService.calculateDeliveryCost(1000))
                .isEqualTo(200);

        assertThat(OrderService.calculateDeliveryCost(500))
                .isEqualTo(200);
    }


}