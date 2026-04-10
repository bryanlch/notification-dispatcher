package com.notification.infrastructure.adapter.outbound;

import com.notification.application.port.outbound.NotificationSenderPort;
import com.notification.domain.exception.NotificationSendException;
import com.notification.domain.model.ChannelType;
import com.notification.domain.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsAdapter implements NotificationSenderPort {

    private static final Logger log = LoggerFactory.getLogger(SmsAdapter.class);

    @Override
    public void send(Notification notification) {
        log.info("Sending SMS/WhatsApp notification: notificationId={}, recipient={}",
            notification.notificationId(), notification.recipientAddress());

        try {
            // TODO: Implement SMS/WhatsApp API integration
            // For SMS: Twilio, Vonage, etc.
            // For WhatsApp: Twilio WhatsApp API, MessageBird, etc.
            
            if (notification.channelType() == ChannelType.SMS) {
                log.warn("SMS adapter is a placeholder. Message not sent: {}",
                    notification.message());
            } else if (notification.channelType() == ChannelType.WHATSAPP) {
                log.warn("WhatsApp adapter is a placeholder. Message not sent: {}",
                    notification.message());
            }

            log.info("SMS/WhatsApp notification processed (mock): notificationId={}",
                notification.notificationId());
        } catch (Exception e) {
            throw new NotificationSendException(
                "Failed to send SMS/WhatsApp notification: " + notification.notificationId(), e);
        }
    }

    @Override
    public boolean supports(Notification notification) {
        return notification.channelType() == ChannelType.SMS 
            || notification.channelType() == ChannelType.WHATSAPP;
    }
}
