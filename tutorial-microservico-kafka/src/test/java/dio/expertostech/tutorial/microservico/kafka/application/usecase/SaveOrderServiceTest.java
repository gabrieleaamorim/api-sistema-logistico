package dio.expertostech.tutorial.microservico.kafka.application.usecase;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.junit.jupiter.api.Assertions.assertThrows;
import dio.expertostech.tutorial.microservico.kafka.data.OrderData;
import dio.expertostech.tutorial.microservico.kafka.data.OrderResponse;
import dio.expertostech.tutorial.microservico.kafka.domain.model.Order;
import dio.expertostech.tutorial.microservico.kafka.domain.port.out.OrderEventPort;
import dio.expertostech.tutorial.microservico.kafka.domain.port.out.OrderRepositoryPort;

@ExtendWith(MockitoExtension.class)
public class SaveOrderServiceTest {

    @InjectMocks
    private SaveOrderService saveOrderService;

    @Mock
    private OrderRepositoryPort repositoryPort;

    @Mock
    private OrderEventPort eventPort;

    @Test
    void execute_saves_and_publishes_response() {
        OrderData orderData = new OrderData();
        orderData.setCode("01");
        orderData.setNameItem("Shampoo");
        orderData.setValue(BigDecimal.valueOf(50.00));

        saveOrderService.execute(orderData);

        verify(repositoryPort).save(any(Order.class));
        verify(eventPort).publishResponse(any(OrderResponse.class));
    }

    @Test
    void execute_when_save_fails_does_not_publish() {
        OrderData orderData = new OrderData();
        orderData.setCode("01");
        orderData.setNameItem("Shampoo");
        orderData.setValue(BigDecimal.valueOf(50.00));
        doThrow(new RuntimeException("DB error")).when(repositoryPort).save(any(Order.class));

        assertThrows(RuntimeException.class, () -> saveOrderService.execute(orderData));

        verify(eventPort, never()).publishResponse(any());
    }
}
