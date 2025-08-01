package com.lyrst;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.logging.Log;
import jakarta.inject.Inject;
import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;
import jakarta.ws.rs.client.ClientResponseContext;
import jakarta.ws.rs.client.ClientResponseFilter;
import jakarta.ws.rs.ext.Provider;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import org.apache.commons.io.IOUtils;

/**
 * Logging interceptor that logs incoming requests and outgoing responses on the Rest controller.
 */
@SuppressWarnings("unused")
@Provider
public class ClientLoggingInterceptor implements
    ClientRequestFilter,
    ClientResponseFilter {

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Inject
  public ClientLoggingInterceptor() {
  }

  /**
   * logs incoming requests
   *
   * @param requestContext contains all information about the incoming request
   */
  @Override
  public void filter(
      final ClientRequestContext requestContext) throws JsonProcessingException {

    Log.infof("Outgoing request: %s %s - %s - %s",
        requestContext.getMethod(),
        requestContext.getUri().toASCIIString(),
        objectMapper.writeValueAsString(requestContext.getHeaders()),
        requestContext.hasEntity() ? requestContext.getEntity()
            : "Outgoing request has no content, body is empty");
  }

  /**
   * logs outgoing responses
   *
   * @param requestContext  contains all information about the incoming request that belongs to the
   *                        response
   * @param responseContext contains all information about the outgoing response
   */
  @Override
  public void filter(
      final ClientRequestContext requestContext,
      final ClientResponseContext responseContext) throws JsonProcessingException {

    Log.infof("Incoming response: %s %s (%s %s) - %s - %s",
        requestContext.getMethod(),
        requestContext.getUri().toASCIIString(),
        responseContext.getStatusInfo().getStatusCode(),
        responseContext.getStatusInfo().getReasonPhrase(),
        objectMapper.writeValueAsString(responseContext.getHeaders()),
        responseContext.hasEntity()
            ? readEntityStream(responseContext)
            : "Outgoing response has no content, body is empty");
  }

  private String readEntityStream(final ClientResponseContext responseContext) {
    ByteArrayOutputStream outStream = new ByteArrayOutputStream();
    final InputStream inputStream = responseContext.getEntityStream();
    final StringBuilder builder = new StringBuilder();
    try {
      IOUtils.copy(inputStream, outStream);
      byte[] requestEntity = outStream.toByteArray();
      if (requestEntity.length > 0) {

        String contentType = responseContext.getHeaderString("Content-Type");
        if (contentType != null &&
            contentType.startsWith("application/zip")) {
          // For binary content, just log a placeholder instead of the actual content
          long contentLength = requestEntity.length;
          builder.append(String.format("[Binary content of type %s, size: %d bytes]",
              contentType, contentLength));
        } else {
          builder.append(new String(requestEntity, Charset.defaultCharset()));
        }


      }
      responseContext.setEntityStream(new ByteArrayInputStream(requestEntity));
    } catch (IOException ex) {
      Log.warnf("Exception occurred while reading entity stream: ", ex);
    }
    return builder.toString();
  }
}
