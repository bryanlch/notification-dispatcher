package com.notification.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class NotificationTest {

    @Test
    void record_shouldCreateNotification() {
        var now = Instant.now();

        Notification notification = new Notification(
            "notif-001",
            ChannelType.EMAIL,
            "user-001",
            "test@example.com",
            "Test Subject",
            "<h1>Hello</h1>",
            now
        );

        assertEquals("notif-001", notification.notificationId());
        assertEquals(ChannelType.EMAIL, notification.channelType());
        assertEquals("user-001", notification.recipientId());
        assertEquals("test@example.com", notification.recipientAddress());
        assertEquals("Test Subject", notification.subject());
        assertEquals("<h1>Hello</h1>", notification.message());
        assertEquals(now, notification.createdAt());
    }
}
