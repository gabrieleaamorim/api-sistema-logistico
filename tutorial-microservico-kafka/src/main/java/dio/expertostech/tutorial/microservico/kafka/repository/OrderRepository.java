package dio.expertostech.tutorial.microservico.kafka.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import dio.expertostech.tutorial.microservico.kafka.model.MongoOrders;

public interface OrderRepository extends MongoRepository<MongoOrders, String> {

    @Query(value="{'nameItem': '?0'}", fields = "{'code' :  1, 'value':  1}")
    List<MongoOrders> findByNameProduct(String nameItem);

    Optional<MongoOrders> findByCode(String code);
}
