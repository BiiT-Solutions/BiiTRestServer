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

                    eventHandler(event, topic);
                } else {
                    EventsLogger.debug(this.getClass(), "Ignoring event with my own token.");
                }
            });
        }
    }

    public void eventHandler(Event event, String topic) {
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
