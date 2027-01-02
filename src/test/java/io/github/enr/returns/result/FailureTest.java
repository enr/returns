package io.github.enr.returns.result;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import io.github.enr.returns.testsupport.RandomStrings;
import io.github.enr.returns.testsupport.ResultAssertions;

class FailureTest {

  @Test
  void testErrorMessage() {
    String fallback = "fallback-" + RandomStrings.withLength(10);
    String errorMessage = "error-" + RandomStrings.withLength(10);
    Result<String> result = Result.failure(errorMessage);
    ResultAssertions.verifyFailureFromMessage(result, errorMessage, fallback);
    assertThat(result.isFailureOfKind(UnclassifiedError.class)).as("Response class is failure of kind unclassified")
        .isTrue();
    assertThat(result.is(UnclassifiedError.class)).as("Response class is unclassified").isTrue();
    assertThat(result.isUnclassified()).as("Response class is unclassified").isTrue();
    UnclassifiedError ge = result.kind();
    assertThat(ge).as("Response kind").isNotNull();
  }

  @Test
  void testErrorMessageWithArguments() {
    String fallback = "fallback-" + RandomStrings.withLength(10);
    String errorMessageTemplate = "error-%s";
    String errorMessageArg = "test";
    String expectedErrorMessage = "error-test";
    Result<String> result = Result.failure(errorMessageTemplate, errorMessageArg);
    ResultAssertions.verifyFailureFromMessage(result, expectedErrorMessage, fallback);
  }

  @Test
  void testCause() {
    String fallback = "fallback-" + RandomStrings.withLength(10);
    String errorMessage = "error-" + RandomStrings.withLength(10);
    Exception cause = new Exception(errorMessage);
    Result<String> result = Result.failure(cause);
    ResultAssertions.verifyFailureFromThrowable(result, cause, fallback);
  }

  private static class FooError implements ErrorKind {
  }
  private static class BarError implements ErrorKind {
  }
  private static class ChildFooError extends FooError {
  }

  @Test
  void testKindOnResult() {
    String fallback = "fallback-" + RandomStrings.withLength(10);
    String errorMessage = "error-" + RandomStrings.withLength(10);
    Exception cause = new Exception(errorMessage);
    Result<String> result = Result.failure(new FooError(), cause, errorMessage);
    ResultAssertions.verifyFailureFromThrowable(result, cause, fallback);

    assertThat(result.isFailureOfKind(FooError.class)).as("Response class is failure of kind foo").isTrue();
    assertThat(result.is(FooError.class)).as("Response class is foo").isTrue();
    FooError ae = result.kind();
    assertThat(ae).as("Response is foo").isNotNull();
    assertThat(result.isUnclassified()).as("Response class is unclassified").isFalse();
    Assertions.assertThrows(ClassCastException.class, () -> {
      BarError be = result.kind();
    });
  }

  @Test
  void testKindInheritance() {
    String errorMessage = "error-" + RandomStrings.withLength(10);
    Result<String> result = Result.failure(new ChildFooError(), errorMessage);
    assertThat(result.is(ChildFooError.class)).as("exact match").isTrue();
    assertThat(result.is(FooError.class)).as("parent kind match").isTrue();
    assertThat(result.is(BarError.class)).as("unrelated kind").isFalse();
    assertThat(result.isFailureOfKind(FooError.class)).as("isFailureOfKind parent").isTrue();
  }

  @Test
  void testErrorMessageWithKind() {
    String fallback = "fallback-" + RandomStrings.withLength(10);
    String errorMessage = "error-" + RandomStrings.withLength(10);
    Result<String> result = Result.failure(new FooError(), errorMessage);
    ResultAssertions.verifyFailureFromMessage(result, errorMessage, fallback);

    assertThat(result.isFailureOfKind(FooError.class)).as("Response class is failure of kind foo").isTrue();
    assertThat(result.is(FooError.class)).as("Response class is foo").isTrue();
    assertThat(result.is(BarError.class)).as("Response class is foo").isFalse();
    FooError ae = result.kind();
    assertThat(ae).as("Response is foo").isNotNull();
    assertThat(result.isUnclassified()).as("Response class is unclassified").isFalse();
    Assertions.assertThrows(ClassCastException.class, () -> {
      BarError be = result.kind();
    });
  }

  @Test
  void failureFromNullStringThrowsNpe() {
    Assertions.assertThrows(NullPointerException.class, () -> Result.failure((String) null));
  }

  @Test
  void failureWithMismatchedFormatArgsUsesTheRawMessage() {
    Result<String> result = Result.failure("error: %s and %s", "only-one-arg");
    assertThat(result.explanation()).as("explanation").isEqualTo("error: %s and %s");
  }

  @Test
  void percentInMessageKeepsMessageAndCause() {
    Exception cause = new Exception("boom");
    for (String message : new String[] {"disk 100%", "disk 100% full", "50%!"}) {
      Result<String> withTrailingCause = Result.failure(message, cause);
      assertThat(withTrailingCause.explanation()).as("explanation").isEqualTo(message);
      assertThat(withTrailingCause.cause()).as("cause").contains(cause);
      Result<String> withLeadingCause = Result.failure(cause, message, "arg");
      assertThat(withLeadingCause.explanation()).as("explanation").isEqualTo(message);
      assertThat(withLeadingCause.cause()).as("cause").contains(cause);
    }
  }

  @Test
  void nullMessageFallsBackToTheCause() {
    Exception withoutMessage = new Exception();
    Exception withMessage = new Exception("boom");
    assertThat(Result.failure(withoutMessage, withoutMessage.getMessage()).explanation()).isEqualTo("generic error");
    assertThat(Result.failure(withMessage, (String) null).explanation()).isEqualTo("boom");
    assertThat(Result.failure(new FooError(), withMessage, null).explanation()).isEqualTo("boom");
    assertThat(Result.failure(withMessage, (String) null, "arg").explanation()).isEqualTo("boom");
  }
}
