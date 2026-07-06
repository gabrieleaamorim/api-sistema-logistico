package dio.expertostech.tutorial.microservico.kafka.adapter.in.kafka;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import dio.expertostech.tutorial.microservico.kafka.data.OrderData;
import dio.expertostech.tutorial.microservico.kafka.data.OrderResponse;
import dio.expertostech.tutorial.microservico.kafka.domain.port.in.SaveOrderUseCase;
import dio.expertostech.tutorial.microservico.kafka.domain.port.out.OrderEventPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaOrderConsumer {

    private final SaveOrderUseCase saveOrderUseCase;
    private final OrderEventPort eventPort;

    @RetryableTopic(
        attempts = "3",
        topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
        exclude = {DuplicateKeyException.class}
    )
    @KafkaListener(topics = "SaveOrder", groupId = "MicroserviceSaveOrder")
    public void consume(OrderData order) {
        log.info("Order received: {}", order);
        saveOrderUseCase.execute(order);
    }

    @DltHandler
    public void handleDlt(OrderData order, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("Message sent to DLQ after all retries failed. topic={}, code={}", topic, order.getCode());
        OrderResponse response = new OrderResponse();
        response.setCode(order.getCode());
        response.setStatus("Error");
        response.setMessage("Order already exists or could not be saved after retries.");
        eventPort.publishResponse(response);
    }
}