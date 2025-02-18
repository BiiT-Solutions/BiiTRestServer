package com.biit.server.kafka;

import com.biit.kafka.events.Event;
import com.biit.kafka.events.EventSubject;
import com.biit.kafka.logger.EventsLogger;
import com.biit.server.token.TemporalToken;
import com.biit.server.token.TemporalTokenController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.TimeZone;


@Controller
public class TemporalTokenEventController {

    public static final String TEMPORAL_TOKEN_GENERATION = "Temporal Token";

    private final TemporalTokenController temporalTokenController;

    @Value("${spring.application.name:#{null}}")
    private String applicationName;


    public TemporalTokenEventController(@Autowired(required = false) TemporalTokenConsumerListener temporalTokenConsumerListener,
                                        TemporalTokenController temporalTokenController) {
        this.temporalTokenController = temporalTokenController;

        if (temporalTokenConsumerListener != null) {
            //Listens to user manager events on Kafka Streams.
            temporalTokenConsumerListener.addListener((event, offset, groupId, key, partition, topic, timeStamp) -> {
                //I have not sent this event!
                if (!Objects.equals(event.getReplyTo(), applicationName)) {
                    EventsLogger.debug(this.getClass(), "Received event '{}' on topic '{}', group '{}', key '{}', partition '{}' at '{}'",
                            event, topic, groupId, key, partition, LocalDateTime.ofInstant(Instant.ofEpochMilli(timeStamp),
                                    TimeZone.getDefault().toZoneId()));

                    eventHandler(event, key, partition, topic, timeStamp);
                } else {
                    EventsLogger.debug(this.getClass(), "Ignoring event with my own token.");
                }
            });
        }
    }

    public void eventHandler(Event event, String key, int partition, String topic, long timeStamp) {
        //Is it a token?
        if (EventSubject.CREATED.name().equalsIgnoreCase(event.getSubject())
                && Objects.equals(event.getTag(), TEMPORAL_TOKEN_GENERATION)) {
            try {
                final TemporalToken temporalToken = getToken(event);
                EventsLogger.info(this.getClass(), "Received token '{}' on topic '{}'.", temporalToken.getContent(), topic);
                temporalTokenController.addTemporalToken(temporalToken);
            } catch (Exception e) {
                EventsLogger.errorMessage(this.getClass(), e);
            }
        }
    }


    private TemporalToken getToken(Event event) {
        return event.getEntity(TemporalToken.class);
    }


}
