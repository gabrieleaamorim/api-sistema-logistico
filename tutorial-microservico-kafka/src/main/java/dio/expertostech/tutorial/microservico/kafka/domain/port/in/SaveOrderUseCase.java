package dio.expertostech.tutorial.microservico.kafka.domain.port.in;

import dio.expertostech.tutorial.microservico.kafka.data.OrderData;

public interface SaveOrderUseCase {
    void execute(OrderData order);
}