package dio.expertostech.tutorial.microservico.kafka.adapter.out.messaging;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import dio.expertostech.tutorial.microservico.kafka.data.OrderResponse;
import dio.expertostech.tutorial.microservico.kafka.domain.port.out.OrderEventPort;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class KafkaEventAdapter implements OrderEventPort {

    private final KafkaTemplate<String, OrderResponse> kafkaTemplate;

    @Override
    public void publishResponse(OrderResponse response) {
        kafkaTemplate.send("SaveOrderResponse", response);
    }
}