package com.notification.domain.exception;

import com.notification.domain.model.ChannelType;

public class UnsupportedChannelException extends RuntimeException {
    public UnsupportedChannelException(ChannelType channelType) {
        super("Unsupported channel type: " + channelType);
    }
}
