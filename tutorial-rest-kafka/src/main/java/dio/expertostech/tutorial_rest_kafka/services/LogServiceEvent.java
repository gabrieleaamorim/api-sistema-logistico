package dio.expertostech.tutorial_rest_kafka.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import dio.expertostech.tutorial_rest_kafka.exception.KafkaEventException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LogServiceEvent {

    private static final Logger log = LoggerFactory.getLogger(LogServiceEvent.class);
    private final KafkaTemplate<Object, Object> template;

    @CircuitBreaker(name = "kafkaCircuitBreaker", fallbackMethod = "fallback")
    public <T> void addEvent(String topic, T data) {
        try {
            template.send(topic, data);
            log.info("Message sent to topic [{}]: {}", topic, data);
        } catch (Exception e) {
            log.error("Error sending message to topic [{}]: {}", topic, e.getMessage());
            throw new KafkaEventException(
                String.format("Failed to send message to topic [%s]: %s", topic, e.getMessage()), e
            );
        }
    }

    public <T> void fallback(String topic, T data, Throwable ex) {
        log.error("Circuit breaker OPEN — Kafka unavailable. topic={}, error={}", topic, ex.getMessage());
        throw new KafkaEventException(
            String.format("Kafka service unavailable for topic [%s]. Please try again later.", topic), ex
        );
    }

}
