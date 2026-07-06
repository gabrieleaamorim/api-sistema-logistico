package dio.expertostech.tutorial.microservico.kafka.application.usecase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import dio.expertostech.tutorial.microservico.kafka.data.OrderResponseDTO;
import dio.expertostech.tutorial.microservico.kafka.domain.model.Order;
import dio.expertostech.tutorial.microservico.kafka.domain.port.out.OrderRepositoryPort;

@ExtendWith(MockitoExtension.class)
public class QueryOrderServiceTest {

    @InjectMocks
    private QueryOrderService queryOrderService;

    @Mock
    private OrderRepositoryPort repositoryPort;

    @Test
    void find_by_product_list() {
        Order order = Order.builder()
                .code("01").nameItem("Shampoo").value(BigDecimal.valueOf(50.00)).build();
        when(repositoryPort.findByNameItem("Shampoo")).thenReturn(List.of(order));

        List<OrderResponseDTO> result = queryOrderService.findByProduct("Shampoo");

        assertEquals(1, result.size());
        assertEquals("Shampoo", result.get(0).getNameItem());
    }

    @Test
    void find_by_product_not_found() {
        when(repositoryPort.findByNameItem("Shampoo")).thenReturn(List.of());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> queryOrderService.findByProduct("Shampoo"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void find_by_code_success() {
        Order order = Order.builder()
                .code("01").nameItem("Shampoo").value(BigDecimal.valueOf(50.00)).build();
        when(repositoryPort.findByCode("01")).thenReturn(Optional.of(order));

        OrderResponseDTO result = queryOrderService.findByCode("01");

        assertEquals("01", result.getCode());
        assertEquals("Shampoo", result.getNameItem());
    }

    @Test
    void find_by_code_not_found() {
        when(repositoryPort.findByCode("99")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> queryOrderService.findByCode("99"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
