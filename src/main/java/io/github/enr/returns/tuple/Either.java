package io.github.enr.returns.tuple;

/**
 * A value of one of two types.
 *
 * @param <L> the type of the left value
 * @param <R> the type of the right value
 */
public sealed interface Either<L, R> permits Left, Right {

  /**
   * Tells whether this holds the left value.
   *
   * @return true if there is the left value
   */
  default boolean isLeft() {
    return false;
  }

  /**
   * Tells whether this holds the right value.
   *
   * @return true if there is the right value
   */
  default boolean isRight() {
    return false;
  }

  /**
   * Returns the left value.
   *
   * @return the left value
   * @throws java.util.NoSuchElementException if this holds the right value
   */
  L left();

  /**
   * Returns the right value.
   *
   * @return the right value
   * @throws java.util.NoSuchElementException if this holds the left value
   */
  R right();

  /**
   * Creates an instance holding the left value.
   *
   * @param <L> the type of the left value
   * @param <R> the type of the right value
   * @param left the value
   * @return the new instance
   */
  public static <L, R> Either<L, R> left(L left) {
    return new Left<>(left);
  }

  /**
   * Creates an instance holding the right value.
   *
   * @param <L> the type of the left value
   * @param <R> the type of the right value
   * @param right the value
   * @return the new instance
   */
  public static <L, R> Either<L, R> right(R right) {
    return new Right<>(right);
  }
}
