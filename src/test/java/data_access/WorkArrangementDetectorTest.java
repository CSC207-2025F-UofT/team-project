package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.WorkArrangement;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Checks listing labels, description context and ambiguous work arrangements. */
class WorkArrangementDetectorTest {
  @ParameterizedTest
  @CsvSource(
      value = {
        "Intern|Toronto|Work from home|REMOTE",
        "Intern|REMOTE - Canada|''|REMOTE",
        "Intern (Hybrid)|Toronto|This role is remote.|HYBRID",
        "Intern|Toronto|Work arrangement: on-site|ONSITE",
        "Intern|''|This is an in-person internship.|ONSITE",
        "Intern|''|You will work remotely.|REMOTE",
        "Intern|''|This role is fully remote.|REMOTE",
        "Intern|''|This is a hybrid position.|HYBRID",
        "Intern|''|We offer a hybrid work schedule.|HYBRID",
        "Intern|''|We use a hybrid working model.|HYBRID",
        "Intern|''|We offer a remote work arrangement.|REMOTE",
        "Intern|''|Expect an on-site work environment.|ONSITE",
        "Intern|''|We do not offer a hybrid work schedule.|UNKNOWN",
        "Intern|''|Remote work arrangements are not available.|UNKNOWN",
        "Intern|''|We build hybrid models for forecasting.|UNKNOWN",
        "Intern|''|This is not a remote role.|UNKNOWN",
        "Intern|''|On-site parking and remote interviews.|UNKNOWN",
        "Remote Sensing Intern|Toronto|''|UNKNOWN",
        "Intern (Remote)|Onsite|''|UNKNOWN",
        "Intern|''|This role is remote or hybrid.|REMOTE/HYBRID",
        "Intern|Toronto|Employees cannot work remotely. Java required.|UNKNOWN",
        "Intern|Toronto|You will not be working remotely. Java required.|UNKNOWN",
        "Intern|Toronto|You will be working remotely. Java required.|REMOTE",
        "Intern|Toronto|You will not be working remotely. This is a hybrid role.|HYBRID",
        "Intern|Toronto|Employees can't work remotely. This is an on-site role.|ONSITE",
        "Intern|Toronto|You may not work fully remotely.|UNKNOWN",
        "Intern|Toronto|Employees are not allowed to work remotely. Java required.|UNKNOWN",
        "Intern|Toronto|You will not be permitted to work remotely. On-site role.|ONSITE",
        "Intern|Toronto|This is an on-site role. Interviews are fully remote."
            + " Java required.|ONSITE",
        "Intern|Toronto|Interviews will be held fully remote. This is a hybrid role.|HYBRID",
        "Intern|Toronto|After interviews, the role is fully remote.|REMOTE",
        "Intern|Toronto|This is an on-site role. Interviews may be remote or in person."
            + " Java required.|ONSITE",
        "Intern|Toronto|Remote or in-person interviews. This is a hybrid role.|HYBRID",
        "Intern|Toronto|This role is remote or in person. Java required.|REMOTE/ONSITE",
        "Intern|Remote/Hybrid- New York City|''|REMOTE/HYBRID",
        "Intern|Remote/Hybrid/Onsite|''|REMOTE/HYBRID/ONSITE",
        "Intern|Hybrid / Remote – New York City|''|REMOTE/HYBRID",
        "Intern|''|This internship can be remote or hybrid.|REMOTE/HYBRID",
        "Intern|''|This role is not remote or hybrid.|UNKNOWN",
        "Intern|Toronto|''|UNKNOWN"
      },
      delimiter = '|')
  void detectsArrangement(String title, String location, String description, String expected) {
    Set<WorkArrangement> modes =
        "UNKNOWN".equals(expected)
            ? Set.of()
            : Arrays.stream(expected.split("/"))
                .map(WorkArrangement::valueOf)
                .collect(Collectors.toSet());
    assertEquals(modes, WorkArrangementDetector.detect(title, location, description));
  }
}
