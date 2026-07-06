package dio.expertostech.tutorial.microservico.kafka.adapter.in.kafka;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.verify;
import dio.expertostech.tutorial.microservico.kafka.data.OrderData;
import dio.expertostech.tutorial.microservico.kafka.data.OrderResponse;
import dio.expertostech.tutorial.microservico.kafka.domain.port.in.SaveOrderUseCase;
import dio.expertostech.tutorial.microservico.kafka.domain.port.out.OrderEventPort;

@ExtendWith(MockitoExtension.class)
public class KafkaOrderConsumerTest {

    @InjectMocks
    private KafkaOrderConsumer kafkaOrderConsumer;

    @Mock
    private SaveOrderUseCase saveOrderUseCase;

    @Mock
    private OrderEventPort eventPort;

    @Test
    void consume_order_delegates_to_use_case() {
        OrderData orderData = new OrderData();
        orderData.setCode("01");
        orderData.setNameItem("Shampoo");
        orderData.setValue(BigDecimal.valueOf(50.00));

        kafkaOrderConsumer.consume(orderData);

        verify(saveOrderUseCase).execute(orderData);
    }

    @Test
    void handle_dlt_publishes_error_response() {
        OrderData orderData = new OrderData();
        orderData.setCode("01");
        orderData.setNameItem("Shampoo");
        orderData.setValue(BigDecimal.valueOf(50.00));

        kafkaOrderConsumer.handleDlt(orderData, "SaveOrder-dlt");

        verify(eventPort).publishResponse(any(OrderResponse.class));
    }
}
