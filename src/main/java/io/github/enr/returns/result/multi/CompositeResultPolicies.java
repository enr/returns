package io.github.enr.returns.result.multi;

/**
 * The policies that decide the state of a {@link CompositeResult}.
 *
 * @param <T> the type of the values of the single results
 * @param success decides if the composite is successful
 * @param skip decides if the composite is skipped
 * @param failure decides if the composite is failed
 */
public record CompositeResultPolicies<T>(CompositeResultSuccessPolicy<T> success, CompositeResultSkipPolicy<T> skip,
    CompositeResultFailurePolicy<T> failure) {

  /**
   * Returns policies that give the composite a state only if all its results have it.
   *
   * @param <T> the type of the values of the single results
   * @return the policies
   */
  public static <T> CompositeResultPolicies<T> all() {
    return new CompositeResultPolicies<>(CompositeResultSuccessPolicy.all(), CompositeResultSkipPolicy.all(),
        CompositeResultFailurePolicy.all());
  }

  /**
   * Returns policies that give the composite a state if at least one of its results has it.
   *
   * @param <T> the type of the values of the single results
   * @return the policies
   */
  public static <T> CompositeResultPolicies<T> atLeastOne() {
    return new CompositeResultPolicies<>(CompositeResultSuccessPolicy.atLeastOne(),
        CompositeResultSkipPolicy.atLeastOne(), CompositeResultFailurePolicy.atLeastOne());
  }
}
