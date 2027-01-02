package io.github.enr.returns.result.multi;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

import io.github.enr.returns.result.ErrorKind;
import io.github.enr.returns.result.Result;
import io.github.enr.returns.result.uni.Failure;

/**
 * A result made of many results.
 *
 * <p>
 * The states are mutually exclusive: failure takes precedence over success, and success takes
 * precedence over skip. So a composite matching both the failure and the success policy is only
 * failed.
 *
 * @param <T> the type of the values of the single results
 */
public final class CompositeResult<T> implements Result<Collection<T>> {

  private static final String EOL = "\n";

  private final CompositeResultSuccessPolicy<T> successPolicy;
  private final CompositeResultFailurePolicy<T> failurePolicy;
  private final CompositeResultSkipPolicy<T> skipPolicy;

  private final List<Result<T>> results = new ArrayList<>();

  private CompositeResult(CompositeResultPolicies<T> policies) {
    this.successPolicy = Objects.requireNonNull(policies.success(), "success policy must not be null");
    this.skipPolicy = Objects.requireNonNull(policies.skip(), "skip policy must not be null");
    this.failurePolicy = Objects.requireNonNull(policies.failure(), "failure policy must not be null");
  }

  /**
   * Adds the given results to this one.
   *
   * @param results the results to add
   * @throws NullPointerException if the collection or one of the results is null
   */
  public void addAll(Collection<Result<T>> results) {
    Objects.requireNonNull(results, "results must not be null");
    for (Result<T> r : results) {
      add(r);
    }
  }

  /**
   * Adds the given result to this one.
   *
   * @param result the result to add
   * @throws NullPointerException if {@code result} is null
   */
  public void add(Result<T> result) {
    results.add(Objects.requireNonNull(result, "result must not be null"));
  }

  /**
   * Returns the results this one is made of.
   *
   * @return an unmodifiable copy of the results, in the order they were added
   */
  public Collection<Result<T>> results() {
    return List.copyOf(results);
  }

  /**
   * Tells whether only some of the results are successful.
   *
   * @return true if at least 1 success but not all success
   */
  public boolean isPartial() {
    int successes = success().size();
    return successes > 0 && successes != results.size();
  }

  /**
   * The failures explanations or, if no failure and the result is not successful, the skip reasons.
   */
  @Override
  public String explanation() {
    Collection<Result<T>> fail = results.stream().filter(Result::isFailed).toList();
    if (!fail.isEmpty()) {
      return describe(fail, "errors");
    }
    Collection<Result<T>> skip = results.stream().filter(Result::isSkipped).toList();
    if (!skip.isEmpty() && !isSuccessful()) {
      return describe(skip, "skipped");
    }
    return null;
  }

  private static <T> String describe(Collection<Result<T>> items, String label) {
    StringBuilder sb = new StringBuilder();
    sb.append("Got ").append(items.size()).append(' ').append(label).append(':');
    items.stream().forEach(f -> sb.append(EOL).append("- ").append(f.explanation()));
    return sb.toString();
  }

  /**
   * The cause of the first failed result having one.
   */
  @Override
  public Optional<Throwable> cause() {
    return results.stream().filter(Result::isFailed).map(Result::cause).flatMap(Optional::stream).findFirst();
  }

  @Override
  public boolean isComposite() {
    return true;
  }

  @Override
  public boolean isFailed() {
    return failurePolicy.apply(view());
  }

  @Override
  public boolean isSuccessful() {
    return !isFailed() && successPolicy.apply(view());
  }

  @Override
  public boolean isSkipped() {
    return !isFailed() && !successPolicy.apply(view()) && skipPolicy.apply(view());
  }

  @Override
  public boolean is(Class<? extends ErrorKind> errorKind) {
    return results.stream().anyMatch(r -> r.is(errorKind));
  }

  @Override
  public <K extends ErrorKind> Optional<K> kind(Class<K> errorKind) {
    return results.stream().map(r -> r.kind(errorKind)).flatMap(Optional::stream).findFirst();
  }

  @Override
  public boolean isErrorAnd(Predicate<Failure<Collection<T>>> predicate) {
    return isFailed() && results.stream().filter(Result::isFailed).map(Result::<Collection<T>>copyUnsuccessful)
        .anyMatch(r -> r.isErrorAnd(predicate));
  }

  // read-only and not copied: policies are evaluated at every status check
  private Collection<Result<T>> view() {
    return Collections.unmodifiableList(results);
  }

  private Collection<Result<T>> success() {
    return results.stream().filter(Result::isSuccessful).toList();
  }

  /**
   * Values for the successful results
   */
  @Override
  public Collection<T> unwrap() {
    return success().stream().map(Result::unwrap).toList();
  }

  @Override
  public String toString() {
    return "CompositeResult " + results;
  }

  /**
   * Creates a composite without results, to be added with {@link #add(Result)}.
   *
   * @param <T> the type of the values of the single results
   * @param policies decide the state of the composite from the ones of its results
   * @return the composite
   * @throws NullPointerException if {@code policies} or one of them is null
   */
  public static <T> CompositeResult<T> empty(CompositeResultPolicies<T> policies) {
    Objects.requireNonNull(policies, "policies must not be null");
    return new CompositeResult<>(policies);
  }
}
