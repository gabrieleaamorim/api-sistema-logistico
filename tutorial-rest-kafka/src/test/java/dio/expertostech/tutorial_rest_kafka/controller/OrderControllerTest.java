package dio.expertostech.tutorial_rest_kafka.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dio.expertostech.tutorial_rest_kafka.data.OrderData;
import dio.expertostech.tutorial_rest_kafka.services.LogServiceEvent;

import tools.jackson.databind.ObjectMapper;
import java.math.BigDecimal;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LogServiceEvent serviceEvent;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should addEvent is called")
    void should_addEvent_called() throws Exception {

        OrderData order = new OrderData();
        order.setNameItem("Notebook");
        order.setCode("01");
        order.setValue(BigDecimal.valueOf(50.00));

        mockMvc.perform(post("/api/save-order")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isOk())
                .andExpect(content().string("Success"));

        verify(serviceEvent).addEvent(eq("SaveOrder"), any());
    }

    @Test
    @DisplayName("Should response is Bad Request")
    void should_response_is_bad_request() throws Exception {

        OrderData order = new OrderData();
        order.setCode("");
        order.setNameItem("Shampoo");
        order.setValue(BigDecimal.valueOf(25.00));

        mockMvc.perform(post("/api/save-order")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(order)))
                .andExpect(status().isBadRequest());

        verify(serviceEvent, never()).addEvent(any(), any());
    }
}

