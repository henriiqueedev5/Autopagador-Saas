package com.autopagador.dto;

import java.time.Instant;
import java.util.List;

public class ErrorResponse {
  private Instant timestamp;
  private String path;
  private String message;
  private List<String> details;

  public ErrorResponse(Instant timestamp, String path, String message, List<String> details) {
    this.timestamp = timestamp;
    this.path = path;
    this.message = message;
    this.details = details;
  }

  public Instant getTimestamp() {
    return timestamp;
  }

  public String getPath() {
    return path;
  }

  public String getMessage() {
    return message;
  }

  public List<String> getDetails() {
    return details;
  }
}
