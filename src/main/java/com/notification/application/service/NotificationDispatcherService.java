package com.notification.application.service;

import com.notification.application.port.inbound.SendNotificationUseCase;
import com.notification.application.port.outbound.NotificationSenderPort;
import com.notification.domain.exception.UnsupportedChannelException;
import com.notification.domain.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationDispatcherService implements SendNotificationUseCase {

    private static final Logger log = LoggerFactory.getLogger(NotificationDispatcherService.class);

    private final List<NotificationSenderPort> senderPorts;

    public NotificationDispatcherService(List<NotificationSenderPort> senderPorts) {
        this.senderPorts = senderPorts;
    }

    @Override
    public void send(Notification notification) {
        log.info("Dispatching notification: notificationId={}, channelType={}", 
            notification.notificationId(), notification.channelType());

        var sender = senderPorts.stream()
            .filter(port -> port.supports(notification))
            .findFirst()
            .orElseThrow(() -> new UnsupportedChannelException(notification.channelType()));

        sender.send(notification);

        log.info("Notification sent successfully: notificationId={}", notification.notificationId());
    }
}
