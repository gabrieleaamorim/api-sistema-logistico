package dio.expertostech.tutorial.microservico.kafka.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import dio.expertostech.tutorial.microservico.kafka.data.OrderData;
import dio.expertostech.tutorial.microservico.kafka.data.OrderResponse;
import dio.expertostech.tutorial.microservico.kafka.model.MongoOrders;
import dio.expertostech.tutorial.microservico.kafka.repository.OrderRepository;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class SaveOrderRepository {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private KafkaTemplate<String, OrderResponse> kafkaTemplate;

    @Autowired
    private OrderRepository orderRepository;

    @RetryableTopic(
            attempts = "3",
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
            exclude = {DuplicateKeyException.class}
    )
    @KafkaListener(topics = "SaveOrder", groupId = "MicroserviceSaveOrder")
    public void execute(OrderData order) {
        log.info("Order received: {}", order);
        saveOrder(order);
        log.info("Order persisted and response published. code={}", order.getCode());
    }

    @PostConstruct
    public void init() {
        log.info("URI MONGO: {}", mongoTemplate.getDb().getName());
    }

    @DltHandler
    public void handleDlt(OrderData order, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("Message sent to DLQ after all retries failed. topic={}, code={}", topic, order.getCode());

        OrderResponse response = new OrderResponse();
        response.setCode(order.getCode());
        response.setStatus("Error");
        response.setMessage("Order already exists or could not be saved after retries.");

        kafkaTemplate.send("SaveOrderResponse", response);
    }

    private void saveOrder(OrderData order) {

        MongoOrders mongoOrders = new MongoOrders();
        mongoOrders.setCode(order.getCode());
        mongoOrders.setNameItem(order.getNameItem());
        mongoOrders.setValue(order.getValue());

        MongoOrders saved = orderRepository.save(mongoOrders);

        log.info("SALVO NO MONGO: {}", saved);
        log.info("ID GERADO: {}", saved.getId());

        // TESTE 1
        boolean exists = orderRepository.findById(saved.getId()).isPresent();
        log.info("ACHOU APOS SALVAR? {}", exists);

        // TESTE 2
        long total = orderRepository.count();
        log.info("TOTAL REGISTROS: {}", total);

        log.info("DATABASE: {}", mongoTemplate.getDb().getName());

        log.info("COLLECTIONS: {}", mongoTemplate.getCollectionNames());
    }

}
