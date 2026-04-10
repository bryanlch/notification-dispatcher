package com.notification.application.service;

import com.notification.application.port.outbound.NotificationSenderPort;
import com.notification.domain.exception.UnsupportedChannelException;
import com.notification.domain.model.ChannelType;
import com.notification.domain.model.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationDispatcherServiceTest {

    @Mock
    private NotificationSenderPort emailSender;

    @Mock
    private NotificationSenderPort telegramSender;

    private NotificationDispatcherService dispatcherService;

    @BeforeEach
    void setUp() {
        when(emailSender.supports(any())).thenAnswer(invocation -> {
            Notification n = invocation.getArgument(0);
            return n.channelType() == ChannelType.EMAIL;
        });
        when(telegramSender.supports(any())).thenAnswer(invocation -> {
            Notification n = invocation.getArgument(0);
            return n.channelType() == ChannelType.TELEGRAM;
        });

        dispatcherService = new NotificationDispatcherService(
            List.of(emailSender, telegramSender)
        );
    }

    @Test
    void send_emailNotification_shouldDelegateToEmailSender() {
        Notification notification = new Notification(
            "notif-001",
            ChannelType.EMAIL,
            "user-001",
            "test@example.com",
            "Test Subject",
            "<h1>Hello</h1>",
            Instant.now()
        );

        dispatcherService.send(notification);

        verify(emailSender).send(notification);
        verify(telegramSender, never()).send(any());
    }

    @Test
    void send_telegramNotification_shouldDelegateToTelegramSender() {
        Notification notification = new Notification(
            "notif-002",
            ChannelType.TELEGRAM,
            "user-002",
            "@chat_id_123",
            null,
            "Telegram message",
            Instant.now()
        );

        dispatcherService.send(notification);

        verify(telegramSender).send(notification);
        verify(emailSender, never()).send(any());
    }

    @Test
    void send_unsupportedChannel_shouldThrowException() {
        Notification notification = new Notification(
            "notif-003",
            ChannelType.SMS,
            "user-003",
            "+1234567890",
            null,
            "SMS message",
            Instant.now()
        );

        assertThrows(UnsupportedChannelException.class, () -> 
            dispatcherService.send(notification)
        );
    }
}
