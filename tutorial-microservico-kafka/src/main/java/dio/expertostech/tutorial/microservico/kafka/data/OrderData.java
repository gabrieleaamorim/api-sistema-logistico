package dio.expertostech.tutorial.microservico.kafka.data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderData {

    @NotBlank(message = "Code cannot be blank.")
    private String code;

    @NotEmpty(message= "NameItem cannot be empty.")
    private String nameItem;

    @NotNull(message = "The value must be greater than 0.")
    @Positive()
    private BigDecimal value;
}
