package com.biit.server.kafka;

import com.biit.kafka.events.Event;
import com.biit.kafka.events.EventSubject;
import com.biit.kafka.logger.EventsLogger;
import com.biit.server.kafka.model.User;
import com.biit.server.security.RevokedTokensController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.TimeZone;


@Controller
public class UserEventController {

    public static final String REVOCATION_EVENT_TAG = "Revoked Token";

    private final RevokedTokensController revokedTokensController;


    public UserEventController(@Autowired(required = false) UserEventConsumerListener userEventConsumerListener,
                               RevokedTokensController revokedTokensController) {
        this.revokedTokensController = revokedTokensController;

        if (userEventConsumerListener != null) {
            //Listens to user manager events on Kafka Streams.
            userEventConsumerListener.addListener((event, offset, groupId, key, partition, topic, timeStamp) -> {
                EventsLogger.debug(this.getClass(), "Received event '{}' on topic '{}', group '{}', key '{}', partition '{}' at '{}'",
                        event, topic, groupId, key, partition, LocalDateTime.ofInstant(Instant.ofEpochMilli(timeStamp),
                                TimeZone.getDefault().toZoneId()));

                eventHandler(event, key, partition, topic, timeStamp);
            });
        }
    }

    public void eventHandler(Event event, String key, int partition, String topic, long timeStamp) {
        if (EventSubject.DELETED.name().equalsIgnoreCase(event.getSubject())
                || (EventSubject.UPDATED.name().equalsIgnoreCase(event.getSubject()) && Objects.equals(event.getTag(), REVOCATION_EVENT_TAG))) {
            EventsLogger.info(this.getClass(), "Update on roles has been received!");
            final User user = getUser(event);
            revokedTokensController.setRevoked(user.getUsername());
        }
    }


    private User getUser(Event event) {
        return event.getEntity(User.class);
    }


}
