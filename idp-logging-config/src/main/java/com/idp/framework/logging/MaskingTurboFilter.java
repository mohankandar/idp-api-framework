package com.idp.framework.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.turbo.TurboFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.slf4j.Marker;

/**
 * Logback TurboFilter that masks sensitive patterns in log messages.
 */
public class MaskingTurboFilter extends TurboFilter {

    @Override
    public FilterReply decide(Marker marker, Logger logger, Level level,
                              String format, Object[] params, Throwable t) {
        // Masking is applied at the message converter level, not here.
        // This filter exists for backward compatibility with logback-spring.xml reference.
        return FilterReply.NEUTRAL;
    }
}
