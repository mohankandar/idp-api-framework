package com.idp.framework.logging;

import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;
import com.idp.framework.core.util.MaskingUtil;

/**
 * Logback converter that masks sensitive data patterns in log messages.
 */
public class MaskingMessageConverter extends ClassicConverter {

    @Override
    public String convert(ILoggingEvent event) {
        String message = event.getFormattedMessage();
        if (message == null) return "";
        return MaskingUtil.maskAll(message);
    }
}
