package dio.expertostech.tutorial.microservico.kafka.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import dio.expertostech.tutorial.microservico.kafka.data.OrderResponseDTO;
import dio.expertostech.tutorial.microservico.kafka.model.MongoOrders;
import dio.expertostech.tutorial.microservico.kafka.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderQueryService {

    private final OrderRepository orderRepository;

    public List<OrderResponseDTO> findByProduct(String nameItem) {
        log.info("Querying orders with nameItem: {}", nameItem);
        try {
            List<MongoOrders> order = orderRepository.findByNameProduct(nameItem);
            if(order.isEmpty()) {
                log.warn("No orders found with nameItem: {}", nameItem);
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No orders found with nameItem: " + nameItem);
            }
            return order.stream()
                        .map(this::mapToDTO)
                        .toList();
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error querying orders with nameItem: {}", nameItem, e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error querying orders with nameItem: " + nameItem, e);
        }
    }

    public OrderResponseDTO findByCode(String code) {
        log.info("Querying order with code: {}", code);

        MongoOrders order = orderRepository.findByCode(code).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found with code: " + code));
        return mapToDTO(order);
    }

    private OrderResponseDTO mapToDTO(MongoOrders order) {
        return OrderResponseDTO.builder()
                .code(order.getCode())
                .nameItem(order.getNameItem())
                .value(order.getValue())
                .build();
    }
}
