package com.idp.framework.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.idp.framework.core.audit.AuditEvent;
import com.idp.framework.core.audit.AuditEventPublisher;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Audit event publisher that writes events as structured JSON to a dedicated audit logger.
 * <p>
 * Logger name: {@code com.idp.framework.audit.AUDIT_LOG}
 * <p>
 * This is the fully-implemented log-mode publisher.
 * Database-mode and event-mode are extension points for consuming applications.
 */
public class LoggingAuditEventPublisher implements AuditEventPublisher {

    private static final Logger AUDIT_LOG = LoggerFactory.getLogger("com.idp.framework.audit.AUDIT_LOG");
    private static final Logger ERROR_LOG = LoggerFactory.getLogger(LoggingAuditEventPublisher.class);

    private final ObjectMapper mapper;
    private final IdpAuditProperties properties;

    @SuppressFBWarnings(value = "EI_EXPOSE_REP2",
            justification = "Spring-managed ConfigurationProperties object; storing reference is standard DI pattern")
    public LoggingAuditEventPublisher(IdpAuditProperties properties) {
        this.properties = properties;
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public void publish(AuditEvent event) {
        if (event == null) {
            ERROR_LOG.warn("Attempted to publish null audit event — ignoring");
            return;
        }

        try {
            String json = mapper.writeValueAsString(event);
            AUDIT_LOG.info(json);
        } catch (JsonProcessingException e) {
            handleFailure("Failed to serialize audit event", e);
        } catch (Exception e) {
            handleFailure("Unexpected error publishing audit event", e);
        }
    }

    private void handleFailure(String message, Exception e) {
        if (properties.isFailOnError()) {
            throw new AuditPublishException(message, e);
        } else {
            ERROR_LOG.error("{}: {}", message, e.getMessage(), e);
        }
    }
}
