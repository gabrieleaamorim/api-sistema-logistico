package dio.expertostech.tutorial_rest_kafka.services;

import dio.expertostech.tutorial_rest_kafka.data.OrderResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderResponseListener {

    private static final Logger log = LoggerFactory.getLogger(OrderResponseListener.class);

    @KafkaListener(topics = "SaveOrderResponse", groupId = "tutorial-rest-kafka-group")
    public void onMessage(OrderResponse response) {
        log.info("Order processed successfully! code={}, status={}, message={}",
                response.getCode(),
                response.getStatus(),
                response.getMessage());
    }
}

