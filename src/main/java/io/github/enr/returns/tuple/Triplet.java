package io.github.enr.returns.tuple;

/**
 * Three values.
 *
 * @param <F> the type of the first value
 * @param <S> the type of the second value
 * @param <T> the type of the third value
 * @param first the first value
 * @param second the second value
 * @param third the third value
 */
public record Triplet<F, S, T>(F first, S second, T third) {

  /**
   * Creates a triplet.
   *
   * @param <F> the type of the first value
   * @param <S> the type of the second value
   * @param <T> the type of the third value
   * @param first the first value
   * @param second the second value
   * @param third the third value
   * @return the triplet
   */
  public static <F, S, T> Triplet<F, S, T> of(F first, S second, T third) {
    return new Triplet<>(first, second, third);
  }

  @Override
  public String toString() {
    return String.format("Triplet(%s, %s, %s)", first, second, third);
  }
}
