package io.github.enr.returns.result;

import java.util.IllegalFormatException;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

import io.github.enr.returns.result.multi.CompositeResult;
import io.github.enr.returns.result.uni.Failure;
import io.github.enr.returns.result.uni.Skip;
import io.github.enr.returns.result.uni.Success;

public sealed interface Result<T> permits Success, Failure, Skip, CompositeResult {

  /**
   * Returns the value of a successful result.
   *
   * @return the value
   * @throws NoSuchElementException if there is no value; it reports the explanation and the cause of
   *         this result, if any
   */
  default T unwrap() {
    throw noValue();
  }

  default boolean isSuccessful() {
    return false;
  }

  default boolean isUnsuccessful() {
    return !isSuccessful();
  }

  default boolean isFailed() {
    return false;
  }

  default boolean isSkipped() {
    return false;
  }

  default boolean isComposite() {
    return false;
  }

  default String explanation() {
    return null;
  }

  default Optional<Throwable> cause() {
    return Optional.empty();
  }

  /**
   * Returns true if this result is failed and the failure matches the given predicate. A failed
   * composite matches if at least one of its failures does.
   */
  default boolean isErrorAnd(Predicate<Failure<T>> predicate) {
    if (!isFailed()) {
      return false;
    }
    if (this instanceof Failure<T> fail) {
      return predicate.test(fail);
    }
    return false;
  }

  /**
   * Produces an {@code Optional} containing the value when this is a successful result and discarding
   * the error, if any.
   */
  default Optional<T> toOptional() {
    return isSuccessful() ? Optional.of(unwrap()) : Optional.empty();
  }

  /**
   * Return the value if the result is marked as "successful", otherwise return {@code fallback}.
   *
   * @param fallback the value to be returned if result is not success, may be null
   * @return the value, if present, otherwise {@code fallback}
   */
  default T orElse(T fallback) {
    return isSuccessful() ? unwrap() : fallback;
  }

  /**
   * Returns the value if the result is successful, otherwise fails with the given message.
   *
   * @param errorMessage the message of the exception
   * @return the value
   * @throws IllegalStateException if the result is not successful; its cause reports the explanation
   *         and the cause of this result, if any
   */
  default T orFail(String errorMessage) {
    if (isSuccessful()) {
      return unwrap();
    }
    throw new IllegalStateException(errorMessage, noValue());
  }

  private NoSuchElementException noValue() {
    String explanation = explanation();
    String message = explanation == null ? "No value present" : "No value present: " + explanation;
    return new NoSuchElementException(message, cause().orElse(null));
  }

  default void ifSuccess(Consumer<T> consumer) {
    if (isSuccessful()) {
      consumer.accept(unwrap());
    }
  }

  /**
   * Returns true if this is a failure of the given kind. For a composite, if at least one of its
   * results is.
   */
  default boolean is(Class<? extends ErrorKind> errorKind) {
    return false;
  }

  /**
   * Shortcut for {@code isFailed() && is(errorKind)}.
   */
  default boolean isFailureOfKind(Class<? extends ErrorKind> errorKind) {
    return isFailed() && is(errorKind);
  }

  default <K extends ErrorKind> K kind() {
    throw new IllegalStateException("Type " + getClass() + " does not have an error kind");
  }

  default boolean isUnclassified() {
    return false;
  }

  public static Result<Nothing> success() {
    return new Success<>(Nothing.INSTANCE);
  }

  public static <T> Result<T> success(T value) {
    return new Success<>(value);
  }

  public static <T> Result<T> skip(String reason) {
    return new Skip<>(reason);
  }

  /**
   * Builds a failure. If {@code errorMessage} is null the message is taken from the cause, if there
   * is one.
   *
   * @throws NullPointerException if {@code kind} is null, or both the message and the cause are
   */
  public static <T> Result<T> failure(ErrorKind kind, Throwable cause, String errorMessage) {
    String message = errorMessage == null && cause != null ? messageOf(cause) : errorMessage;
    return new Failure<>(kind, cause, message);
  }

  public static <T> Result<T> failure(Throwable cause, String errorMessage) {
    return failure(ErrorKind.unclassified(), cause, errorMessage);
  }

  public static <T> Result<T> failure(ErrorKind kind, String errorMessage) {
    return failure(kind, null, errorMessage);
  }

  public static <T> Result<T> failure(String errorMessage) {
    return failure(ErrorKind.unclassified(), null, errorMessage);
  }

  /**
   * Builds a failure with a formatted message. If the last argument is a {@link Throwable} it is also
   * used as the failure cause. An invalid format never hides the error: if {@code fmt} cannot be
   * formatted with the given arguments (e.g. {@code "disk 100%"}) it is used as it is.
   */
  public static <T> Result<T> failure(String fmt, Object... args) {
    Throwable cause = null;
    if (args != null && args.length > 0 && args[args.length - 1] instanceof Throwable t) {
      cause = t;
    }
    return failure(cause, fmt, args);
  }

  /**
   * Builds a failure with a formatted message. If {@code fmt} cannot be formatted with the given
   * arguments it is used as it is.
   */
  public static <T> Result<T> failure(Throwable cause, String fmt, Object... args) {
    return failure(cause, format(fmt, args));
  }

  private static String format(String fmt, Object... args) {
    if (fmt == null) {
      return null;
    }
    try {
      return String.format(fmt, args);
    } catch (IllegalFormatException e) {
      return fmt;
    }
  }

  private static String messageOf(Throwable cause) {
    return cause == null || cause.getMessage() == null ? "generic error" : cause.getMessage();
  }

  public static <T> Result<T> failure(Throwable cause) {
    return failure(cause, messageOf(cause));
  }

  /**
   * Copies an unsuccessful result into a result of a different type, preserving explanation, cause
   * and (for single failures) the error kind. A composite becomes a failure if it is failed, or if at
   * least one of its results is; otherwise it becomes a skip.
   *
   * @throws IllegalArgumentException if {@code source} is successful
   */
  public static <T> Result<T> copyUnsuccessful(Result<?> source) {
    Result<?> src = Objects.requireNonNull(source, "source must not be null");
    if (src instanceof Failure<?> f) {
      return Result.failure(f.kind(), f.cause().orElse(null), f.explanation());
    }
    if (src instanceof Skip<?> s) {
      return Result.skip(s.explanation());
    }
    if (src instanceof CompositeResult<?> c && c.isUnsuccessful()) {
      String explanation = Objects.requireNonNullElseGet(c.explanation(),
          () -> c.results().isEmpty() ? "empty composite result" : "composite result not successful");
      if (c.isFailed() || c.results().stream().anyMatch(Result::isFailed)) {
        return Result.failure(ErrorKind.unclassified(), c.cause().orElse(null), explanation);
      }
      return Result.skip(explanation);
    }
    throw new IllegalArgumentException("Not an unsuccessful result " + source);
  }

  /**
   * @deprecated misspelled, use {@link #copyUnsuccessful(Result)}
   */
  @Deprecated
  public static <T> Result<T> copyUnsuccesful(Result<?> source) {
    return copyUnsuccessful(source);
  }
}
