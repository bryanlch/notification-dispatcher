package com.notification.domain.model;

public record Recipient(
    String recipientId,
    String name,
    String contactInfo
) {}
