package com.notification.domain.model;

import java.time.Instant;

public record Notification(
    String notificationId,
    ChannelType channelType,
    String recipientId,
    String recipientAddress,
    String subject,
    String message,
    Instant createdAt
) {}
