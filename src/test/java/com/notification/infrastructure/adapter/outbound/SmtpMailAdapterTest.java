package com.notification.infrastructure.adapter.outbound;

import com.notification.domain.exception.NotificationSendException;
import com.notification.domain.model.ChannelType;
import com.notification.domain.model.Notification;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmtpMailAdapterTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private MimeMessage mimeMessage;

    private SmtpMailAdapter smtpMailAdapter;

    @BeforeEach
    void setUp() {
        smtpMailAdapter = new SmtpMailAdapter(mailSender, "no-reply@example.com");
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    void send_htmlEmail_shouldSendSuccessfully() {
        Notification notification = new Notification(
            "notif-001",
            ChannelType.EMAIL,
            "user-001",
            "recipient@example.com",
            "Test Subject",
            "<html><body><h1>Hello World</h1></body></html>",
            Instant.now()
        );

        smtpMailAdapter.send(notification);

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void send_plainTextEmail_shouldSendSuccessfully() {
        Notification notification = new Notification(
            "notif-002",
            ChannelType.EMAIL,
            "user-002",
            "recipient@example.com",
            "Test Subject",
            "Plain text message",
            Instant.now()
        );

        smtpMailAdapter.send(notification);

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void supports_emailChannel_shouldReturnTrue() {
        Notification notification = new Notification(
            "notif-003",
            ChannelType.EMAIL,
            "user-003",
            "test@example.com",
            "Subject",
            "Message",
            Instant.now()
        );

        assertTrue(smtpMailAdapter.supports(notification));
    }

    @Test
    void supports_nonEmailChannel_shouldReturnFalse() {
        Notification notification = new Notification(
            "notif-004",
            ChannelType.TELEGRAM,
            "user-004",
            "@chat_id",
            null,
            "Message",
            Instant.now()
        );

        assertFalse(smtpMailAdapter.supports(notification));
    }

    @Test
    void send_whenMailSenderFails_shouldThrowNotificationSendException() {
        Notification notification = new Notification(
            "notif-005",
            ChannelType.EMAIL,
            "user-005",
            "recipient@example.com",
            "Test Subject",
            "Message",
            Instant.now()
        );

        doThrow(new RuntimeException("SMTP connection failed"))
            .when(mailSender).send(any(MimeMessage.class));

        assertThrows(NotificationSendException.class, () ->
            smtpMailAdapter.send(notification)
        );
    }
}
