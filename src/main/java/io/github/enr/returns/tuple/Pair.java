package io.github.enr.returns.tuple;

/**
 * Two values.
 *
 * @param <F> the type of the first value
 * @param <S> the type of the second value
 * @param first the first value
 * @param second the second value
 */
public record Pair<F, S>(F first, S second) {

  /**
   * Creates a pair.
   *
   * @param <F> the type of the first value
   * @param <S> the type of the second value
   * @param first the first value
   * @param second the second value
   * @return the pair
   */
  public static <F, S> Pair<F, S> of(F first, S second) {
    return new Pair<>(first, second);
  }

  @Override
  public String toString() {
    return String.format("Pair(%s, %s)", first, second);
  }
}
