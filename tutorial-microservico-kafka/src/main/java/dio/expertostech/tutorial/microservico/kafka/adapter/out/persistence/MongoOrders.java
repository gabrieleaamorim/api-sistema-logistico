package dio.expertostech.tutorial.microservico.kafka.adapter.out.persistence;

import java.math.BigDecimal;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "orders")
public class MongoOrders {
    @Id
    private String id;

    @Indexed(unique = true)
    private String code;
    private String nameItem;
    private BigDecimal value;
}