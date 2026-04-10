package com.notification.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NotificationEvent(
    @JsonProperty("notification_id") String notificationId,
    @JsonProperty("channel_type") ChannelType channelType,
    @JsonProperty("recipient_id") String recipientId,
    @JsonProperty("recipient_address") String recipientAddress,
    @JsonProperty("subject") String subject,
    @JsonProperty("message") String message,
    @JsonProperty("created_at") Instant createdAt
) {
    public Notification toNotification() {
        return new Notification(
            notificationId,
            channelType,
            recipientId,
            recipientAddress,
            subject,
            message,
            createdAt
        );
    }
}
