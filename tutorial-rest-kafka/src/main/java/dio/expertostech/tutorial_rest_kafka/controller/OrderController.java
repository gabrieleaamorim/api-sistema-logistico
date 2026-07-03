package dio.expertostech.tutorial_rest_kafka.controller;

import dio.expertostech.tutorial_rest_kafka.data.OrderData;
import dio.expertostech.tutorial_rest_kafka.services.LogServiceEvent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Orders", description = "Envio de pedidos via Kafka")
@RestController
@RequiredArgsConstructor
public class OrderController {

    private final LogServiceEvent eventService;

    @Operation(summary = "Envia pedido para processamento", responses = {
        @ApiResponse(responseCode = "200", description = "Pedido enviado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "503", description = "Falha ao publicar no Kafka")
    })
    @PostMapping(path = "/api/save-order")
    public ResponseEntity<String> SalvarPedido(@RequestBody @Valid OrderData order) {
            eventService.addEvent("SaveOrder", order);
            return ResponseEntity.ok("Success");
    }
}
