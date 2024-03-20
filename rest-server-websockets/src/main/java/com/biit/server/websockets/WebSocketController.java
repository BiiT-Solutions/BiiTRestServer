package com.biit.server.websockets;

import com.biit.server.websockets.logger.WebsocketsLogger;
import com.biit.server.websockets.models.MessageContent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

@Controller
public class WebSocketController {

    public static final String MESSAGES_MAPPING = "/messages";
    public static final String ERRORS_MAPPING = "/errors";

    public static final String ECHO_MAPPING = "/echo";

    private final ObjectMapper objectMapper;

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketController(ObjectMapper objectMapper, SimpMessagingTemplate messagingTemplate) {
        this.objectMapper = objectMapper;
        this.messagingTemplate = messagingTemplate;
    }

    private <T> String toJson(T object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }


    public void sendMessage(String message, String type) {
        try {
            WebsocketsLogger.debug(this.getClass(), "Sending message '{}' of type '{}'.", message, type);
            this.messagingTemplate.convertAndSend(WebSocketConfiguration.SOCKET_SEND_PREFIX + MESSAGES_MAPPING,
                    new MessageContent(String.class.getSimpleName(), message, type));
        } catch (Exception e) {
            WebsocketsLogger.errorMessage(this.getClass(), e);
        }
    }


    public void sendMessage(String message, String type, Object parameters) {
        try {
            WebsocketsLogger.debug(this.getClass(), "Sending message '{}' of type '{}' with parameters '{}'.", message, type, parameters);
            this.messagingTemplate.convertAndSend(WebSocketConfiguration.SOCKET_SEND_PREFIX + MESSAGES_MAPPING,
                    new MessageContent(String.class.getSimpleName(), message, type, parameters));
        } catch (Exception e) {
            WebsocketsLogger.errorMessage(this.getClass(), e);
        }
    }

    @MessageExceptionHandler
    @SendToUser(WebSocketConfiguration.SOCKET_SEND_PREFIX + ERRORS_MAPPING)
    public String handleException(Throwable exception) {
        return exception.getMessage();
    }

    /**
     * Only for testing.
     *
     * @param payload
     * @return
     */
    @MessageMapping(ECHO_MAPPING)
    @SendTo(WebSocketConfiguration.SOCKET_SEND_PREFIX + ECHO_MAPPING)
    public String echo(String payload) {
        return "Echoing... " + payload;
    }

}
