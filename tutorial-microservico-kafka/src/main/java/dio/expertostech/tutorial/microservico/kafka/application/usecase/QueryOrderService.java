package dio.expertostech.tutorial.microservico.kafka.application.usecase;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import dio.expertostech.tutorial.microservico.kafka.data.OrderResponseDTO;
import dio.expertostech.tutorial.microservico.kafka.domain.model.Order;
import dio.expertostech.tutorial.microservico.kafka.domain.port.in.QueryOrderUseCase;
import dio.expertostech.tutorial.microservico.kafka.domain.port.out.OrderRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class QueryOrderService implements QueryOrderUseCase {

    private final OrderRepositoryPort repositoryPort;

    @Override
    public OrderResponseDTO findByCode(String code) {
        log.info("Querying order with code: {}", code);
        Order order = repositoryPort.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + code));
        return toDTO(order);
    }

    @Override
    public List<OrderResponseDTO> findByProduct(String nameItem) {
        log.info("Querying orders with nameItem: {}", nameItem);
        List<Order> orders = repositoryPort.findByNameItem(nameItem);
        if (orders.isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No orders found: " + nameItem);
        return orders.stream().map(this::toDTO).toList();
    }

    private OrderResponseDTO toDTO(Order order) {
        return OrderResponseDTO.builder()
                .code(order.getCode())
                .nameItem(order.getNameItem())
                .value(order.getValue())
                .build();
    }
}