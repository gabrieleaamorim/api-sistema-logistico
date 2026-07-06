package dio.expertostech.tutorial.microservico.kafka.domain.port.in;

import java.util.List;

import dio.expertostech.tutorial.microservico.kafka.data.OrderResponseDTO;

public interface QueryOrderUseCase {
    OrderResponseDTO findByCode(String code);
    List<OrderResponseDTO> findByProduct(String nameItem);
}