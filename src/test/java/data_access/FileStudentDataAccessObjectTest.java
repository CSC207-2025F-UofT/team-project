package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Job;
import entity.JobGroup;
import entity.Student;
import entity.StudentFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests for FileStudentDataAccessObject. */
public class FileStudentDataAccessObjectTest {

  @TempDir Path tempDir;

  @Test
  public void jobGroupsAreSavedAndLoadedTest() {
    String csvPath = tempDir.resolve("users.csv").toString();
    Job job =
        new Job(
            "Developer, Backend",
            new ArrayList<>(List.of("Java", "SQL")),
            "Acme, Inc.",
            "2026-11-20",
            "Build things.\nWith \"quotes\", commas.",
            "Toronto, Ontario",
            "$50,000 - $60,000 (estimated)",
            "https://example.com/job");

    FileStudentDataAccessObject dao =
        new FileStudentDataAccessObject(csvPath, new StudentFactory());
    Student student = new Student("Paul", "password");
    student.addJobGroup(new JobGroup("Summer", new ArrayList<>(List.of(job))));
    dao.save(student);

    assertTrue(Files.exists(tempDir.resolve("users_job_groups.json")));

    FileStudentDataAccessObject reloaded =
        new FileStudentDataAccessObject(csvPath, new StudentFactory());
    List<JobGroup> groups = reloaded.get("Paul").getJobGroups();

    assertEquals(1, groups.size());
    assertEquals("Summer", groups.get(0).getName());
    Job loaded = groups.get(0).getJobs().get(0);
    assertEquals(job, loaded);
    assertEquals(job.getDescription(), loaded.getDescription());
    assertEquals(job.getSalary(), loaded.getSalary());
    assertEquals(job.getLocations(), loaded.getLocations());
    assertEquals(job.getSkillsNeeded(), loaded.getSkillsNeeded());
  }
}
