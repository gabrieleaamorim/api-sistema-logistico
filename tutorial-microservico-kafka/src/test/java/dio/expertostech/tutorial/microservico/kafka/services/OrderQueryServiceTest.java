package dio.expertostech.tutorial.microservico.kafka.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;

import dio.expertostech.tutorial.microservico.kafka.model.MongoOrders;
import dio.expertostech.tutorial.microservico.kafka.repository.OrderRepository;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import dio.expertostech.tutorial.microservico.kafka.data.OrderResponseDTO;

@ExtendWith(MockitoExtension.class)
public class OrderQueryServiceTest {

    @InjectMocks
    private OrderQueryService orderQueryService;

    @Mock
    private OrderRepository orderRepository;
    
    @Test
    void find_by_product_list() {
        // Arrange
        MongoOrders mongoOrders = new MongoOrders();
        mongoOrders.setCode("01");
        mongoOrders.setNameItem("Shampoo");
        mongoOrders.setValue(BigDecimal.valueOf(50.00));
        when(orderRepository.findByNameProduct("Shampoo")).thenReturn(List.of(mongoOrders));


        // Act
        List<OrderResponseDTO> result = orderQueryService.findByProduct("Shampoo");

        // Assert
        assertEquals(1, result.size());
        assertEquals("Shampoo", result.get(0).getNameItem());      
    }

    
    @Test
    void find_by_product_not_found() {
        // Arrange        
        when(orderRepository.findByNameProduct("Shampoo")).thenReturn(List.of());

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> orderQueryService.findByProduct("Shampoo"));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    
    @Test
    void find_by_product_error() {
        // Arrange
        when(orderRepository.findByNameProduct("Shampoo")).thenThrow(new RuntimeException("Internal Server Error"));

        // Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> orderQueryService.findByProduct("Shampoo"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
    }

    @Test
    void find_code_success() {
        // Arrange
        MongoOrders mongoOrders = new MongoOrders();
        mongoOrders.setCode("01");
        mongoOrders.setNameItem("Shampoo");
        mongoOrders.setValue(BigDecimal.valueOf(50.00));
        when(orderRepository.findByCode("01")).thenReturn(Optional.of(mongoOrders));


        // Act
        OrderResponseDTO result = orderQueryService.findByCode("01");

        // Assert
        assertEquals("01", result.getCode());
        assertEquals("Shampoo", result.getNameItem());
        assertEquals(BigDecimal.valueOf(50.00), result.getValue());
    }

    @Test
    void find_code_not_found() {
        //Arrange
        when(orderRepository.findByCode("01")).thenReturn(Optional.empty());

        //Act & Assert
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> orderQueryService.findByCode("01"));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}