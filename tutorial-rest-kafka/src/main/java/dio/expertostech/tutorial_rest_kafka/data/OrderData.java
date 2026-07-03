package dio.expertostech.tutorial_rest_kafka.data;

import jakarta.validation.constraints.*;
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
