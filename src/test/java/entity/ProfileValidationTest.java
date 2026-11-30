package entity;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Checks the profile entity's validation even when values do not come from the editor. */
class ProfileValidationTest {
  @Test
  void rejectsBlankStudentId() {
    assertThrows(IllegalArgumentException.class, () -> new User("  ", "Alex", ""));
  }

  @ParameterizedTest
  @ValueSource(ints = {999, 10000})
  void rejectsGraduationYearsOutsideTheFourDigitRange(int year) {
    assertThrows(IllegalArgumentException.class, () -> profile(year, Optional.empty()));
  }

  @Test
  void rejectsUnknownAsPreferredWorkArrangement() {
    assertThrows(
        IllegalArgumentException.class, () -> profile(2028, Optional.of(WorkArrangement.UNKNOWN)));
  }

  private static QualificationProfile profile(int year, Optional<WorkArrangement> arrangement) {
    return new QualificationProfile(
        new User("student-1", "Alex", ""), "Math", year, List.of("Java"), List.of(), List.of(),
        arrangement);
  }
}
