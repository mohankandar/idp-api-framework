package com.idp.framework.security.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.idp.framework.core.api.ApiResponse;
import com.idp.framework.core.api.ErrorCode;
import com.idp.framework.core.api.ErrorDetail;
import com.idp.framework.core.logging.IdpLoggingConstants;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class IdpAuthenticationEntryPoint implements AuthenticationEntryPoint {

  private final ObjectMapper objectMapper;

  @SuppressFBWarnings(
          value = "EI_EXPOSE_REP2",
          justification = "Injected ObjectMapper is a framework-managed collaborator reference."
  )
  public IdpAuthenticationEntryPoint(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  @Override
  public void commence(
      HttpServletRequest request,
      HttpServletResponse response,
      AuthenticationException authException
  ) throws IOException {

    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");

    Map<String, Object> details = new LinkedHashMap<>();
    details.put("path", request.getRequestURI());
    details.put("method", request.getMethod());

    String correlationId = MDC.get(IdpLoggingConstants.MDC_CORRELATION_ID);
    if (correlationId != null && !correlationId.isBlank()) {
      details.put("correlationId", correlationId);
      response.setHeader(IdpLoggingConstants.CORRELATION_HEADER, correlationId);
    }

    String message = "Unauthorized";
    ApiResponse<Void> body = ApiResponse.error(ErrorDetail.of(ErrorCode.UNAUTHORIZED, message, details));

    objectMapper.writeValue(response.getOutputStream(), body);
  }
}
