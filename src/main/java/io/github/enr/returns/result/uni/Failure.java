package io.github.enr.returns.result.uni;

import java.util.Objects;
import java.util.Optional;

import io.github.enr.returns.result.ErrorKind;
import io.github.enr.returns.result.Result;
import io.github.enr.returns.result.UnclassifiedError;
import io.github.enr.testexclusions.Generated;

/**
 * The result of a failed operation.
 *
 * @param <T> the type the value would have had
 */
public final class Failure<T> implements Result<T> {

  private final ErrorKind kind;
  private final String message;
  private final Throwable cause;

  /**
   * Creates a failure.
   *
   * @param kind the error kind
   * @param cause the exception that caused the failure, may be null
   * @param message the explanation of the failure
   * @throws NullPointerException if {@code kind} or {@code message} is null
   */
  public Failure(ErrorKind kind, Throwable cause, String message) {
    this.kind = Objects.requireNonNull(kind, "kind must not be null");
    this.message = Objects.requireNonNull(message, "message must not be null");
    this.cause = cause;
  }

  @Override
  public boolean isFailed() {
    return true;
  }

  @Override
  public Optional<Throwable> cause() {
    return Optional.ofNullable(cause);
  }

  @Override
  public String explanation() {
    return message;
  }

  @Override
  public boolean is(Class<? extends ErrorKind> errorKind) {
    // kind is always not null
    return errorKind.isAssignableFrom(kind.getClass());
  }

  @Override
  public boolean isFailureOfKind(Class<? extends ErrorKind> errorKind) {
    return is(errorKind);
  }

  @Override
  @SuppressWarnings("unchecked")
  public <K extends ErrorKind> K kind() {
    return (K) kind;
  }

  @Override
  public <K extends ErrorKind> Optional<K> kind(Class<K> errorKind) {
    return errorKind.isInstance(kind) ? Optional.of(errorKind.cast(kind)) : Optional.empty();
  }

  @Override
  public boolean isUnclassified() {
    return UnclassifiedError.INSTANCE.equals(kind);
  }

  @Override
  public boolean equals(Object obj) {
    return obj instanceof Failure<?> other && kind.equals(other.kind) && message.equals(other.message)
        && Objects.equals(cause, other.cause);
  }

  @Override
  public int hashCode() {
    return Objects.hash(kind, message, cause);
  }

  @Generated
  @Override
  public String toString() {
    StringBuilder builder = new StringBuilder();
    builder.append("Failure [kind=");
    builder.append(kind);
    builder.append(", message=");
    builder.append(message);
    builder.append(", cause=");
    builder.append(cause);
    builder.append("]");
    return builder.toString();
  }

}
