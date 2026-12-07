package entity;

import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Tests validation of job posting fields and identifiers. */
class JobPostingValidationTest {

  @Test
  void rejectsUnknownMixedWithAnAdvertisedWorkArrangement() {
    JobPosting.Builder builder = new JobPosting.Builder("greenhouse", "example", "101");
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> builder.workArrangements(Set.of(WorkArrangement.UNKNOWN, WorkArrangement.REMOTE)));
  }

  @Test
  void testRejectsBlankRequiredField() {
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> new JobPosting.Builder(
            "greenhouse", "example", "101")
            .title(" ")
            .company("Example Company")
            .location("Toronto")
            .descriptionText("Java programming")
            .applicationUrl("https://example.com/jobs/101")
            .build());
  }

  @Test
  void testRejectsColonInIdentity() {
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> new JobPosting.Builder(
            "green:house", "example", "101")
            .title("Software Engineering Intern")
            .company("Example Company")
            .location("Toronto")
            .descriptionText("Java programming")
            .applicationUrl("https://example.com/jobs/101")
            .build());
  }
}
