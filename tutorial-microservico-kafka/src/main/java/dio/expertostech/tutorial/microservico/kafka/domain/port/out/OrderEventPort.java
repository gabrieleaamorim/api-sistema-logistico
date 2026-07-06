package dio.expertostech.tutorial.microservico.kafka.domain.port.out;

import dio.expertostech.tutorial.microservico.kafka.data.OrderResponse;

public interface OrderEventPort {
    void publishResponse(OrderResponse response);
}