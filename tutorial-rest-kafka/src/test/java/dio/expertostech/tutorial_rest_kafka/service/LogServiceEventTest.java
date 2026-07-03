package dio.expertostech.tutorial_rest_kafka.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import dio.expertostech.tutorial_rest_kafka.exception.KafkaEventException;
import dio.expertostech.tutorial_rest_kafka.services.LogServiceEvent;

@ExtendWith(MockitoExtension.class)
public class LogServiceEventTest {

    @InjectMocks
    private LogServiceEvent serviceEvent;

    @Mock
    private KafkaTemplate<Object, Object> kafkaTemplate;

    @Test
    @DisplayName("Should addEvent is called correct")
    void should_addEvent_is_called_correct() throws Exception {
        String topic = "TestTopic";
        String data = "TestData";

        serviceEvent.addEvent(topic, data);

        verify(kafkaTemplate).send(topic, data);
    }

    @Test
    @DisplayName("Should addEvent throw RuntimeException with correct message on failure")
    void should_addEvent_is_called_with_exception() {
        String topic = "TestTopic";
        String data = "TestData";

        doThrow(new RuntimeException("Kafka error")).when(kafkaTemplate).send(topic, data);

        KafkaEventException exception = assertThrows(
            KafkaEventException.class,
            () -> serviceEvent.addEvent(topic, data)
        );

        assertEquals(
            "Failed to send message to topic [TestTopic]: Kafka error",
            exception.getMessage()
        );
    }

}
