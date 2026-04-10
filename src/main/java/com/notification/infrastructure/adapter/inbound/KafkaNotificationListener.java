package com.notification.infrastructure.adapter.inbound;

import com.notification.application.port.inbound.SendNotificationUseCase;
import com.notification.domain.model.Notification;
import com.notification.domain.model.NotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class KafkaNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(KafkaNotificationListener.class);

    private final SendNotificationUseCase sendNotificationUseCase;

    public KafkaNotificationListener(SendNotificationUseCase sendNotificationUseCase) {
        this.sendNotificationUseCase = sendNotificationUseCase;
    }

    @KafkaListener(
        topics = "${notification.kafka.topic}",
        groupId = "${spring.kafka.consumer.group-id}",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void listen(
            @Payload NotificationEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        log.info("Received notification event: notificationId={}, partition={}, offset={}",
            event.notificationId(), partition, offset);

        try {
            Notification notification = event.toNotification();
            sendNotificationUseCase.send(notification);
            log.info("Notification processed successfully: notificationId={}", notification.notificationId());
        } catch (Exception e) {
            log.error("Failed to process notification: notificationId={}, error={}",
                event.notificationId(), e.getMessage(), e);
            throw e;
        }
    }
}
