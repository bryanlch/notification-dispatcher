package com.notification.infrastructure.adapter.outbound;

import com.notification.application.port.outbound.NotificationSenderPort;
import com.notification.domain.exception.NotificationSendException;
import com.notification.domain.model.ChannelType;
import com.notification.domain.model.Notification;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
public class SmtpMailAdapter implements NotificationSenderPort {

    private static final Logger log = LoggerFactory.getLogger(SmtpMailAdapter.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public SmtpMailAdapter(
            JavaMailSender mailSender,
            @Value("${notification.smtp.from}") String fromAddress
    ) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    @Override
    public void send(Notification notification) {
        log.info("Sending email notification: notificationId={}, to={}",
            notification.notificationId(), notification.recipientAddress());

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(fromAddress);
            helper.setTo(notification.recipientAddress());
            helper.setSubject(notification.subject() != null ? notification.subject() : "Notification");
            helper.setText(notification.message(), isHtmlContent(notification.message()));

            mailSender.send(mimeMessage);

            log.info("Email sent successfully: notificationId={}, to={}",
                notification.notificationId(), notification.recipientAddress());
        } catch (MessagingException e) {
            throw new NotificationSendException(
                "Failed to send email: " + notification.notificationId(), e);
        }
    }

    @Override
    public boolean supports(Notification notification) {
        return notification.channelType() == ChannelType.EMAIL;
    }

    private boolean isHtmlContent(String content) {
        return content != null && content.contains("<") && content.contains(">");
    }
}
