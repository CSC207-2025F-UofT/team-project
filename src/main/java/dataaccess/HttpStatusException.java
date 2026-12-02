package dataaccess;

import usecase.shared.StockDataUnavailableException;

/**
 * Thrown by {@link ApiClient} when a service answers with a status that isn't 2xx. Keeps the
 * status and the body, so a client can tell a real failure from an answer it expects, such as
 * Twelve Data's HTTP 400 "no data for these dates". The body is never put in the message.
 */
final class HttpStatusException extends StockDataUnavailableException {

  private final int code;
  private final transient String body;

  /**
   * Creates the exception.
   *
   * @param message what failed and why, without the body
   * @param code the HTTP status
   * @param body the response body; empty if there was none
   */
  HttpStatusException(String message, int code, String body) {
    super(message);
    this.code = code;
    this.body = body;
  }

  /**
   * Returns the HTTP status.
   *
   * @return the status, for example 429
   */
  int code() {
    return code;
  }

  /**
   * Returns the response body.
   *
   * @return the body; empty if there was none
   */
  String body() {
    return body;
  }
}
