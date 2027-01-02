package io.github.enr.returns.result.uni;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import io.github.enr.returns.result.Result;
import io.github.enr.testexclusions.Generated;

/**
 * The result of a successful operation.
 *
 * @param <T> the type of the value
 */
public final class Success<T> implements Result<T> {

  private final T value;

  /**
   * Creates a successful result.
   *
   * @param value the value
   * @throws NullPointerException if {@code value} is null
   */
  public Success(T value) {
    this.value = Objects.requireNonNull(value, "Value must not be null");
  }

  @Override
  public boolean isSuccessful() {
    return true;
  }

  /**
   * Returns the value.
   *
   * @return the non-null value held by this {@code Result}
   */
  @Override
  public T unwrap() {
    return value;
  }

  @Override
  public void ifSuccess(Consumer<T> consumer) {
    consumer.accept(value);
  }

  @Override
  public Optional<T> toOptional() {
    return Optional.of(value);
  }

  @Override
  public boolean equals(Object obj) {
    return obj instanceof Success<?> other && value.equals(other.value);
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }

  @Generated
  @Override
  public String toString() {
    StringBuilder builder = new StringBuilder();
    builder.append("Success [");
    builder.append(value);
    builder.append("]");
    return builder.toString();
  }

}
