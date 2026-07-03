package dio.expertostech.tutorial.microservico.kafka.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dio.expertostech.tutorial.microservico.kafka.data.OrderResponseDTO;
import dio.expertostech.tutorial.microservico.kafka.model.MongoOrders;
import dio.expertostech.tutorial.microservico.kafka.repository.OrderRepository;
import dio.expertostech.tutorial.microservico.kafka.services.OrderQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Orders", description = "Consulta de pedidos persistidos")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderQueryService orderQueryService;
    private final OrderRepository orderRepository;

    @GetMapping("/debug")
    public List<MongoOrders> debug() {
        return orderRepository.findAll();
    }

    @Operation(summary = "Busca pedidos por produto", responses = {
        @ApiResponse(responseCode = "200", description = "Lista de pedidos encontrados"),
        @ApiResponse(responseCode = "404", description = "Nenhum pedido encontrado")
    })
    @GetMapping("/product/{nameItem}")
    public List<OrderResponseDTO> findByProduct(@PathVariable String nameItem) {
        return orderQueryService.findByProduct(nameItem);
    }

    @Operation(summary = "Busca pedido por código", responses = {
        @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
        @ApiResponse(responseCode = "404", description = "Pedido não encontrado")
    })
    @GetMapping("/code/{code}")
    public OrderResponseDTO findByCode(@PathVariable String code) {
        return orderQueryService.findByCode(code);
    }

}
