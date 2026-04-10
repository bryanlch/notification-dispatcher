package com.notification.infrastructure.adapter.outbound;

import com.notification.application.port.outbound.NotificationSenderPort;
import com.notification.domain.exception.NotificationSendException;
import com.notification.domain.model.ChannelType;
import com.notification.domain.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class TelegramAdapter implements NotificationSenderPort {

    private static final Logger log = LoggerFactory.getLogger(TelegramAdapter.class);

    @Override
    public void send(Notification notification) {
        log.info("Sending Telegram notification: notificationId={}, recipient={}",
            notification.notificationId(), notification.recipientAddress());

        try {
            // TODO: Implement Telegram Bot API integration
            // 1. Get bot token from config
            // 2. Build Telegram API URL
            // 3. Send message via Telegram Bot API
            
            log.warn("Telegram adapter is a placeholder. Message not sent: {}",
                notification.message());
            
            log.info("Telegram notification processed (mock): notificationId={}",
                notification.notificationId());
        } catch (Exception e) {
            throw new NotificationSendException(
                "Failed to send Telegram notification: " + notification.notificationId(), e);
        }
    }

    @Override
    public boolean supports(Notification notification) {
        return notification.channelType() == ChannelType.TELEGRAM;
    }
}
