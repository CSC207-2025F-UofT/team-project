package use_case.add_course;

/** Data access for looking up courses from the course API. */
public interface MemoryCourseDataAccessInterface {
  /** Returns the full course code that matches the given code. */
  String findFullCode(String code);
}
