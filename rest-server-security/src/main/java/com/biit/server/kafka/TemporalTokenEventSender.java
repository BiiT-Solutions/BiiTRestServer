package com.biit.server.kafka;

import com.biit.kafka.events.Event;
import com.biit.kafka.events.EventSubject;
import com.biit.kafka.events.KafkaEventTemplate;
import com.biit.kafka.logger.EventsLogger;
import com.biit.server.token.TemporalToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

import static com.biit.server.kafka.TemporalTokenEventController.TEMPORAL_TOKEN_GENERATION;

@Component
@ConditionalOnExpression("${spring.kafka.enabled:false}")
public class TemporalTokenEventSender {

    @Value("${spring.kafka.temporal.token.topic:temporalToken}")
    private String sendTopic;

    @Value("${spring.application.name:#{null}}")
    private String applicationName;

    private final KafkaEventTemplate kafkaTemplate;

    public TemporalTokenEventSender() {
        this.kafkaTemplate = null;
    }

    @Autowired(required = false)
    public TemporalTokenEventSender(KafkaEventTemplate kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendToken(TemporalToken temporalToken, String executedBy) {
        EventsLogger.debug(this.getClass().getName(), "Preparing for sending events...");
        if (kafkaTemplate != null && sendTopic != null && !sendTopic.isEmpty()) {
            try {
                kafkaTemplate.send(sendTopic, getEvent(temporalToken, executedBy));
                EventsLogger.debug(this.getClass().getName(), "Event with token '{}' send!",
                        temporalToken);
            } catch (Exception e) {
                EventsLogger.errorMessage(this.getClass(), e);
            }
        } else {
            EventsLogger.warning(this.getClass().getName(), "Send topic not defined!");
        }
    }

    private Event getEvent(TemporalToken temporalToken, String executedBy) {
        final Event event = new Event(temporalToken);
        event.setCreatedBy(executedBy);
        event.setMessageId(UUID.randomUUID());
        event.setSubject(EventSubject.CREATED.toString());
        event.setContentType(MediaType.APPLICATION_JSON_VALUE);
        event.setCreatedAt(LocalDateTime.now());
        event.setReplyTo(applicationName);
        event.setTag(TEMPORAL_TOKEN_GENERATION);
        event.setSessionId(UUID.randomUUID());
        return event;
    }

}
