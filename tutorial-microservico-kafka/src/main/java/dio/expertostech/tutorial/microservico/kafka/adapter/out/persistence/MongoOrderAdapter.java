package dio.expertostech.tutorial.microservico.kafka.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import dio.expertostech.tutorial.microservico.kafka.domain.model.Order;
import dio.expertostech.tutorial.microservico.kafka.domain.port.out.OrderRepositoryPort;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class MongoOrderAdapter implements OrderRepositoryPort {

    private final SpringDataOrderRepository repository;

    @Override
    public Order save(Order order) {
        MongoOrders entity = toEntity(order);
        MongoOrders saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Order> findByCode(String code) {
        return repository.findByCode(code).map(this::toDomain);
    }

    @Override
    public List<Order> findByNameItem(String nameItem) {
        return repository.findByNameProduct(nameItem).stream()
                .map(this::toDomain)
                .toList();
    }

    private MongoOrders toEntity(Order order) {
        MongoOrders entity = new MongoOrders();
        entity.setId(order.getId());
        entity.setCode(order.getCode());
        entity.setNameItem(order.getNameItem());
        entity.setValue(order.getValue());
        return entity;
    }

    private Order toDomain(MongoOrders entity) {
        return Order.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .nameItem(entity.getNameItem())
                .value(entity.getValue())
                .build();
    }
}