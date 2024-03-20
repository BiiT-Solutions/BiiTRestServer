package com.biit.server.websockets.models;

/***
 * Example class to send a transloco message to an Angular application.
 */
public class MessageContent {

    private String topic;
    private String payload;
    private String type;

    //Parameters as json content.
    private Object parameters;

    public MessageContent() {
        super();
    }

    public MessageContent(String topic, String payload) {
        this();
        this.topic = topic;
        this.payload = payload;
    }

    public MessageContent(String topic, String payload, String type) {
        this(topic, payload);
        setType(type);
    }

    public MessageContent(String topic, String payload, String type, Object parameters) {
        this(topic, payload, type);
        setParameters(parameters);
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Object getParameters() {
        return parameters;
    }

    public void setParameters(Object parameters) {
        this.parameters = parameters;
    }
}
