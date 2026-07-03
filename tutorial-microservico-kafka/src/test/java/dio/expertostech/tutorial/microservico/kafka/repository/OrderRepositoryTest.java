package dio.expertostech.tutorial.microservico.kafka.repository;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import dio.expertostech.tutorial.microservico.kafka.model.MongoOrders;

@ExtendWith(MockitoExtension.class)
public class OrderRepositoryTest {

    @Mock
    private OrderRepository orderRepository;

    @Test
    void find_by_name_product() throws Exception {

        //Arrange
        MongoOrders mongoOrders = new MongoOrders();
        mongoOrders.setCode("01");
        mongoOrders.setNameItem("Shampoo");
        mongoOrders.setValue(BigDecimal.valueOf(50.00));   
        when(orderRepository.findByNameProduct("Shampoo")).thenReturn(List.of(mongoOrders));
    

        //Act
        MongoOrders result = orderRepository.findByNameProduct("Shampoo").get(0);

        //Assert
        assertEquals("Shampoo", result.getNameItem());
        assertEquals("01", result.getCode());
        assertEquals(BigDecimal.valueOf(50.00), result.getValue());  

    }
}