package dio.expertostech.tutorial_rest_kafka.exception;

public class KafkaEventException extends RuntimeException {
    public KafkaEventException(String message) {
        super(message);
    }

    public KafkaEventException(String message, Throwable cause) {
        super(message, cause);
    }
}