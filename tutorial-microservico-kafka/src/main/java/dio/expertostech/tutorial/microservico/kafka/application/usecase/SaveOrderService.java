package dio.expertostech.tutorial.microservico.kafka.application.usecase;

import org.springframework.stereotype.Service;
import dio.expertostech.tutorial.microservico.kafka.data.OrderData;
import dio.expertostech.tutorial.microservico.kafka.data.OrderResponse;
import dio.expertostech.tutorial.microservico.kafka.domain.model.Order;
import dio.expertostech.tutorial.microservico.kafka.domain.port.in.SaveOrderUseCase;
import dio.expertostech.tutorial.microservico.kafka.domain.port.out.OrderEventPort;
import dio.expertostech.tutorial.microservico.kafka.domain.port.out.OrderRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SaveOrderService implements SaveOrderUseCase {

    private final OrderRepositoryPort repositoryPort;
    private final OrderEventPort eventPort;

    @Override
    public void execute(OrderData orderData) {
        Order order = Order.builder()
                .code(orderData.getCode())
                .nameItem(orderData.getNameItem())
                .value(orderData.getValue())
                .build();

        repositoryPort.save(order);
        log.info("Order persisted. code={}", order.getCode());

        OrderResponse response = new OrderResponse();
        response.setCode(order.getCode());
        response.setStatus("Success");
        response.setMessage("Order saved with success!");
        eventPort.publishResponse(response);
    }
}