package com.notification.application.port.outbound;

import com.notification.domain.model.Notification;

public interface NotificationProducerPort {
    void publish(Notification notification);
}
