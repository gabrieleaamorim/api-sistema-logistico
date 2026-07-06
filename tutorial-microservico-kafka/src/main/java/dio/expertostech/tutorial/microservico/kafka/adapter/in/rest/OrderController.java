package dio.expertostech.tutorial.microservico.kafka.adapter.in.rest;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import dio.expertostech.tutorial.microservico.kafka.data.OrderResponseDTO;
import dio.expertostech.tutorial.microservico.kafka.domain.port.in.QueryOrderUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Orders", description = "Consulta de pedidos persistidos")
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final QueryOrderUseCase queryOrderUseCase;

    @Operation(summary = "Busca pedido por código")
    @GetMapping("/code/{code}")
    public ResponseEntity<OrderResponseDTO> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(queryOrderUseCase.findByCode(code));
    }

    @Operation(summary = "Busca pedidos por produto")
    @GetMapping("/product/{nameItem}")
    public ResponseEntity<List<OrderResponseDTO>> findByProduct(@PathVariable String nameItem) {
        return ResponseEntity.ok(queryOrderUseCase.findByProduct(nameItem));
    }
}