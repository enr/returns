package io.github.enr.returns.result.uni;

import java.util.Objects;

import io.github.enr.returns.result.Result;
import io.github.enr.testexclusions.Generated;

/**
 * The result of an operation that was not executed.
 *
 * @param <T> the type the value would have had
 */
public final class Skip<T> implements Result<T> {

  private final String reason;

  /**
   * Creates a skipped result.
   *
   * @param reason why the operation was skipped, may be null
   */
  public Skip(String reason) {
    this.reason = reason;
  }

  @Override
  public boolean isSkipped() {
    return true;
  }

  @Override
  public String explanation() {
    return reason;
  }

  @Override
  public boolean equals(Object obj) {
    return obj instanceof Skip<?> other && Objects.equals(reason, other.reason);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(reason);
  }

  @Generated
  @Override
  public String toString() {
    StringBuilder builder = new StringBuilder();
    builder.append("Skip [");
    builder.append(reason);
    builder.append("]");
    return builder.toString();
  }

}
