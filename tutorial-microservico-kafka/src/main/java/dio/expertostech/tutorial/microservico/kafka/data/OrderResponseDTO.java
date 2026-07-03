package dio.expertostech.tutorial.microservico.kafka.data;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class OrderResponseDTO {
    String code;
    String nameItem;
    BigDecimal value;
}