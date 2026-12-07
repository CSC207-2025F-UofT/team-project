package data_access;

import entity.JobGroup;
import entity.Student;
import entity.StudentFactory;
import use_case.course_analysis.SkillDataAccessInterface;
import use_case.job_match.JobMatchStudentDataAccessInterface;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;
import use_case.job_grouping.CreateJobGroupDataAccessInterface;
import use_case.add_course.FileCourseDataAccessInterface;
import use_case.undo.UndoDataAccessInterface;

import java.io.*;
import java.util.*;

/** DAO for student data implemented using a File to persist the data. */
public class FileStudentDataAccessObject
    implements SignupUserDataAccessInterface,
        LoginUserDataAccessInterface,
        LogoutUserDataAccessInterface,
        SkillDataAccessInterface,
        CreateJobGroupDataAccessInterface,
        JobMatchStudentDataAccessInterface,
        FileCourseDataAccessInterface,
        UndoDataAccessInterface {

  private static final String HEADER = "username,password";

  private final File csvFile;
  private final Map<String, Integer> headers = new LinkedHashMap<>();
  private final Map<String, Student> accounts = new HashMap<>();

  private String currentUsername;

  /**
   * Construct this DAO for saving to and reading from a local file.
   *
   * @param csvPath the path of the file to save to
   * @param studentFactory factory for creating user objects
   * @throws RuntimeException if there is an IOException when accessing the file
   */
  public FileStudentDataAccessObject(String csvPath, StudentFactory studentFactory) {

    csvFile = new File(csvPath);
    headers.put("username", 0);
    headers.put("password", 1);
    headers.put("courses", 2);
    headers.put("skills", 3);
    headers.put("jobs", 4);

    if (csvFile.length() == 0) {
      save();
    } else {

      try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
        final String header = reader.readLine();

        if (header == null || !header.startsWith(HEADER)) {
          throw new RuntimeException(
              String.format("header should start with%n: %s%n but was:%n%s", HEADER, header));
        }

        String row;
        while ((row = reader.readLine()) != null) {
          if (row.isBlank()) {
            continue;
          }
          // -1 keeps trailing empty columns (e.g. a student with no job groups).
          final String[] col = row.split(",", -1);
          final String username = column(col, "username");
          final String password = column(col, "password");
          final ArrayList<String> courses = splitList(column(col, "courses"));
          final ArrayList<String> skills = splitList(column(col, "skills"));

          final ArrayList<JobGroup> jobGroups = new ArrayList<>();
          for (final String name : splitList(column(col, "jobs"))) {
            jobGroups.add(new JobGroup(name, new ArrayList<>()));
          }

          final Student student =
              studentFactory.create(username, password, courses, skills, jobGroups);
          accounts.put(username, student);
        }
      } catch (IOException ex) {
        throw new RuntimeException(ex);
      }
    }
  }

  /**
   * Returns the named column of a row, or "" if the row is too short (older files have fewer
   * columns).
   */
  private String column(String[] col, String name) {
    final int index = headers.get(name);
    if (index < col.length) {
      return col[index].trim();
    }
    return "";
  }

  /**
   * Splits a ';'-separated field into a list, ignoring blanks. Also accepts the older "[A, B]"
   * format.
   */
  private static ArrayList<String> splitList(String field) {
    String cleaned = field.trim();
    if (cleaned.startsWith("[") && cleaned.endsWith("]")) {
      cleaned = cleaned.substring(1, cleaned.length() - 1);
    }
    final ArrayList<String> result = new ArrayList<>();
    for (String item : cleaned.split("[;,]")) {
      if (!item.isBlank()) {
        result.add(item.trim());
      }
    }
    return result;
  }

  private void save() {
    final BufferedWriter writer;
    try {
      writer = new BufferedWriter(new FileWriter(csvFile));
      writer.write(String.join(",", headers.keySet()));
      writer.newLine();

      for (Student student : accounts.values()) {
        final String line =
            String.format(
                "%s,%s,%s,%s,%s",
                student.getName(),
                student.getPassword(),
                String.join(";", student.getCourses()),
                String.join(";", student.getSkills()),
                String.join(";", student.getJobGroups().stream().map(JobGroup::getName).toList()));
        writer.write(line);
        writer.newLine();
      }

      writer.close();

    } catch (IOException ex) {
      throw new RuntimeException(ex);
    }
  }

  @Override
  public void save(Student student) {
    accounts.put(student.getName(), student);
    this.save();
  }

    @Override
  public Student get(String username) {
    return accounts.get(username);
  }

  @Override
  public void setCurrentUsername(String name) {
    currentUsername = name;
  }

  @Override
  public String getCurrentUsername() {
    return currentUsername;
  }

  @Override
  public boolean existsByName(String identifier) {
    return accounts.containsKey(identifier);
  }

  @Override
  public void changeSkills(Student student) {
    accounts.put(student.getName(), student);
    save();
  }
}
