package dio.expertostech.tutorial.microservico.kafka.services;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.kafka.core.KafkaTemplate;

import dio.expertostech.tutorial.microservico.kafka.data.OrderData;
import dio.expertostech.tutorial.microservico.kafka.data.OrderResponse;
import dio.expertostech.tutorial.microservico.kafka.model.MongoOrders;
import dio.expertostech.tutorial.microservico.kafka.repository.OrderRepository;

@ExtendWith(MockitoExtension.class)
public class SaveOrderRepositoryTest {

    @InjectMocks
    private SaveOrderRepository saveOrderRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private KafkaTemplate<String, OrderResponse> kafkaTemplate;

    @Test
    void save_order_with_success() {
        // Arrange
        OrderData orderData = new OrderData();
        orderData.setCode("01");
        orderData.setNameItem("Shampoo");
        orderData.setValue(java.math.BigDecimal.valueOf(50.00));

        // Act
        saveOrderRepository.execute(orderData);

        // Assert
        verify(orderRepository).save(any(MongoOrders.class));
        verify(kafkaTemplate).send(eq("SaveOrderResponse"), any(OrderResponse.class));
    }

    @Test
    void save_order_already_exists() {
        // Arrange
        OrderData orderData = new OrderData();
        orderData.setCode("01");
        orderData.setNameItem("Shampoo");
        orderData.setValue(java.math.BigDecimal.valueOf(50.00));
        doThrow(new DuplicateKeyException("Duplicate key")).when(orderRepository).save(any(MongoOrders.class));

        // Act & Assert — sem Spring context, @RetryableTopic não intercepta, exceção propaga
        DuplicateKeyException ex = assertThrows(DuplicateKeyException.class, () -> saveOrderRepository.execute(orderData));
        assertNotNull(ex.getMessage());
        verify(kafkaTemplate, never()).send(eq("SaveOrderResponse"), any(OrderResponse.class));
    }

    @Test
    void error_save_order() {
        // Arrange
        OrderData orderData = new OrderData();
        orderData.setCode("01");
        orderData.setNameItem("Shampoo");
        orderData.setValue(java.math.BigDecimal.valueOf(50.00));
        doThrow(new RuntimeException("Database error")).when(orderRepository).save(any(MongoOrders.class));

        // Act & Assert — sem Spring context, @RetryableTopic não intercepta, exceção propaga
        RuntimeException ex = assertThrows(RuntimeException.class, () -> saveOrderRepository.execute(orderData));
        assertNotNull(ex.getMessage());
        verify(kafkaTemplate, never()).send(any(), any());
    }

}
