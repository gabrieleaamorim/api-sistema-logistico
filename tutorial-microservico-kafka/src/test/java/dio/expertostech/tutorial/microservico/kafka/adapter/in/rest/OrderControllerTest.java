package dio.expertostech.tutorial.microservico.kafka.adapter.in.rest;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dio.expertostech.tutorial.microservico.kafka.data.OrderResponseDTO;
import dio.expertostech.tutorial.microservico.kafka.domain.port.in.QueryOrderUseCase;

@ExtendWith(MockitoExtension.class)
public class OrderControllerTest {

    @Mock
    private QueryOrderUseCase queryOrderUseCase;

    @InjectMocks
    private OrderController orderController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(orderController).build();
    }

    @Test
    void find_by_code_returns_200() throws Exception {
        OrderResponseDTO dto = OrderResponseDTO.builder()
                .code("01").nameItem("Shampoo").value(BigDecimal.valueOf(50.00)).build();
        when(queryOrderUseCase.findByCode("01")).thenReturn(dto);

        mockMvc.perform(get("/api/orders/code/01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("01"))
                .andExpect(jsonPath("$.nameItem").value("Shampoo"));
    }

    @Test
    void find_by_product_returns_200() throws Exception {
        OrderResponseDTO dto = OrderResponseDTO.builder()
                .code("01").nameItem("Shampoo").value(BigDecimal.valueOf(50.00)).build();
        when(queryOrderUseCase.findByProduct("Shampoo")).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/orders/product/Shampoo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("01"));
    }
}