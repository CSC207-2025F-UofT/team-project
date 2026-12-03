package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.WorkArrangement;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Checks listing labels, description context and ambiguous work arrangements. */
class WorkArrangementDetectorTest {
  @ParameterizedTest
  @CsvSource(
      value = {
        "Intern|REMOTE - Canada|''|REMOTE",
        "Intern (Hybrid)|Toronto|This role is remote.|HYBRID",
        "Intern|Toronto|Work arrangement: on-site|ONSITE",
        "Intern|''|This is an in-person internship.|ONSITE",
        "Intern|''|You will work remotely.|REMOTE",
        "Intern|''|This role is fully remote.|REMOTE",
        "Intern|''|This is a hybrid position.|HYBRID",
        "Intern|''|This is not a remote role.|UNKNOWN",
        "Intern|''|On-site parking and remote interviews.|UNKNOWN",
        "Remote Sensing Intern|Toronto|''|UNKNOWN",
        "Intern (Remote)|Onsite|''|UNKNOWN",
        "Intern|''|This role is remote or hybrid.|UNKNOWN",
        "Intern|Toronto|''|UNKNOWN"
      },
      delimiter = '|')
  void detectsArrangement(String title, String location, String description, WorkArrangement mode) {
    assertEquals(mode, WorkArrangementDetector.detect(title, location, description));
  }
}
