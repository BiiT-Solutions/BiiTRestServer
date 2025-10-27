package com.biit.server.kafka;

/*-
 * #%L
 * Rest Server Security
 * %%
 * Copyright (C) 2021 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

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

                eventHandler(event);
            });
        }
    }

    public void eventHandler(Event event) {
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
