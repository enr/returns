package io.github.enr.returns.result;

/**
 * Classifies the failures, so that the caller can tell them apart without reading the message. It
 * is usually implemented by an enum.
 */
public interface ErrorKind {

  /**
   * Returns the kind of the failures built without specifying one.
   *
   * @return {@link UnclassifiedError#INSTANCE}
   */
  public static ErrorKind unclassified() {
    return UnclassifiedError.INSTANCE;
  }
}
