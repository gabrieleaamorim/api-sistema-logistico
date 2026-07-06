package dio.expertostech.tutorial.microservico.kafka.domain.port.out;

import java.util.List;
import java.util.Optional;

import dio.expertostech.tutorial.microservico.kafka.domain.model.Order;

public interface OrderRepositoryPort {

    Order save(Order order);

    Optional<Order> findByCode(String code);

    List<Order> findByNameItem(String nameItem);
}
