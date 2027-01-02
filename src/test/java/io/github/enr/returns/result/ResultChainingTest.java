package io.github.enr.returns.result;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.Test;

import io.github.enr.returns.result.multi.CompositeResult;
import io.github.enr.returns.result.multi.CompositeResultPolicies;

class ResultChainingTest {

  enum TestKind implements ErrorKind {
    NOT_FOUND
  }

  enum OtherKind implements ErrorKind {
    OTHER
  }

  private final Exception cause = new Exception("boom");
  private final Result<String> failure = Result.failure(TestKind.NOT_FOUND, cause, "missing");

  @Test
  void mapTransformsTheValue() {
    assertThat(Result.success("abc").map(String::length)).isEqualTo(Result.success(3));
  }

  @Test
  void mapKeepsUnsuccessfulResults() {
    Result<Integer> mapped = failure.map(s -> {
      throw new AssertionError("must not be called");
    });
    assertThat(mapped).isEqualTo(failure);
    assertThat(Result.<String>skip("why").map(String::length)).isEqualTo(Result.skip("why"));
  }

  @Test
  void flatMapReturnsTheResultOfTheFunction() {
    assertThat(Result.success("abc").flatMap(s -> Result.success(s.length()))).isEqualTo(Result.success(3));
    assertThat(Result.success("abc").flatMap(s -> failure)).isSameAs(failure);
  }

  @Test
  void flatMapKeepsUnsuccessfulResults() {
    Result<Integer> mapped = failure.flatMap(s -> {
      throw new AssertionError("must not be called");
    });
    assertThat(mapped).isEqualTo(failure);
  }

  @Test
  void functionsMustNotBeNullOrReturnNull() {
    Result<String> success = Result.success("abc");
    assertThatThrownBy(() -> success.map(s -> null)).isInstanceOf(NullPointerException.class);
    assertThatThrownBy(() -> success.flatMap(s -> null)).isInstanceOf(NullPointerException.class)
        .hasMessage("mapper must not return null");
    assertThatThrownBy(() -> failure.map(null)).isInstanceOf(NullPointerException.class);
    assertThatThrownBy(() -> failure.flatMap(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void compositesCanBeMapped() {
    CompositeResult<String> composite = CompositeResult.empty(CompositeResultPolicies.all());
    composite.add(Result.success("a"));
    assertThat(composite.map(Collection::size)).isEqualTo(Result.success(1));
    composite.add(failure);
    assertThat(composite.map(Collection::size).isFailed()).isTrue();
  }

  @Test
  void orElseGetCallsTheSupplierOnlyIfNeeded() {
    assertThat(failure.orElseGet(() -> "fallback")).isEqualTo("fallback");
    assertThat(Result.success("abc").orElseGet(() -> {
      throw new AssertionError("must not be called");
    })).isEqualTo("abc");
  }

  @Test
  void kindByTypeIsEmptyInsteadOfFailing() {
    assertThat(failure.kind(TestKind.class)).contains(TestKind.NOT_FOUND);
    assertThat(failure.kind(OtherKind.class)).isEmpty();
    assertThat(Result.failure("unclassified").kind(TestKind.class)).isEmpty();
    assertThat(Result.success("abc").kind(TestKind.class)).isEmpty();
  }

  @Test
  void kindOfACompositeIsTheFirstOfThatType() {
    CompositeResult<String> composite = CompositeResult.empty(CompositeResultPolicies.atLeastOne());
    composite.addAll(List.of(Result.success("a"), Result.failure(OtherKind.OTHER, "x"), failure));
    assertThat(composite.kind(TestKind.class)).contains(TestKind.NOT_FOUND);
    assertThat(composite.kind(UnclassifiedError.class)).isEmpty();
  }

  @Test
  void failureWithKindAndFormattedMessage() {
    assertThat(Result.failure(TestKind.NOT_FOUND, "no %s", "file"))
        .isEqualTo(Result.failure(TestKind.NOT_FOUND, "no file"));
    assertThat(Result.failure(TestKind.NOT_FOUND, "no %s", "file", cause))
        .isEqualTo(Result.failure(TestKind.NOT_FOUND, cause, "no file"));
    assertThat(Result.failure(TestKind.NOT_FOUND, cause, "no %s", "file"))
        .isEqualTo(Result.failure(TestKind.NOT_FOUND, cause, "no file"));
    assertThat(Result.failure(TestKind.NOT_FOUND, "disk 100%", cause))
        .isEqualTo(Result.failure(TestKind.NOT_FOUND, cause, "disk 100%"));
  }
}
