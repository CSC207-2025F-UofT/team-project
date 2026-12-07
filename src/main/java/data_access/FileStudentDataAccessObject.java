package data_access;

import entity.Job;
import entity.JobFactory;
import entity.JobGroup;
import entity.Student;
import entity.StudentFactory;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.add_course.FileCourseDataAccessInterface;
import use_case.course_analysis.SkillDataAccessInterface;
import use_case.job_filter.JobFilterDataAccessInterface;
import use_case.job_grouping.CreateJobGroupDataAccessInterface;
import use_case.job_match.JobMatchStudentDataAccessInterface;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;
import use_case.job_grouping.CreateJobGroupDataAccessInterface;
import use_case.add_course.FileCourseDataAccessInterface;
import use_case.undo.UndoDataAccessInterface;

/**
 * DAO for student data implemented using files to persist the data.
 *
 * <p>Students are stored in a CSV file. Their job groups, including every job in each group, are
 * stored in a JSON file next to it (for "users.csv" this is "users_job_groups.json"), because a job
 * has too many fields, some with commas, to fit in a CSV column.
 */
public class FileStudentDataAccessObject
    implements SignupUserDataAccessInterface,
        LoginUserDataAccessInterface,
        LogoutUserDataAccessInterface,
        SkillDataAccessInterface,
        CreateJobGroupDataAccessInterface,
        JobMatchStudentDataAccessInterface,
        FileCourseDataAccessInterface,
        JobFilterDataAccessInterface
        FileCourseDataAccessInterface,
        UndoDataAccessInterface {

  private static final String HEADER = "username,password";

  private final File csvFile;
  private final File jobGroupsFile;
  private final JobFactory jobFactory = new JobFactory();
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
    jobGroupsFile = new File(csvPath.replaceFirst("\\.csv$", "") + "_job_groups.json");
    final Map<String, ArrayList<JobGroup>> savedJobGroups = loadJobGroups();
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

          // Older files only have the group names in the CSV, so fall back to those (empty).
          ArrayList<JobGroup> jobGroups = savedJobGroups.get(username);
          if (jobGroups == null) {
            jobGroups = new ArrayList<>();
            for (final String name : splitList(column(col, "jobs"))) {
              jobGroups.add(new JobGroup(name, new ArrayList<>()));
            }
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

  /**
   * Reads every student's job groups from the job groups file.
   *
   * @return the job groups keyed by username; empty if the file does not exist yet
   */
  private Map<String, ArrayList<JobGroup>> loadJobGroups() {
    final Map<String, ArrayList<JobGroup>> result = new HashMap<>();
    if (!jobGroupsFile.exists() || jobGroupsFile.length() == 0) {
      return result;
    }
    try {
      final JSONObject root =
          new JSONObject(Files.readString(jobGroupsFile.toPath(), StandardCharsets.UTF_8));
      for (String username : root.keySet()) {
        final ArrayList<JobGroup> groups = new ArrayList<>();
        final JSONArray groupsJson = root.getJSONArray(username);
        for (int i = 0; i < groupsJson.length(); i++) {
          final JSONObject groupJson = groupsJson.getJSONObject(i);
          final ArrayList<Job> jobs = new ArrayList<>();
          final JSONArray jobsJson = groupJson.optJSONArray("jobs");
          if (jobsJson != null) {
            for (int j = 0; j < jobsJson.length(); j++) {
              jobs.add(jobFromJson(jobsJson.getJSONObject(j)));
            }
          }
          groups.add(new JobGroup(groupJson.getString("name"), jobs));
        }
        result.put(username, groups);
      }
    } catch (IOException | JSONException ex) {
      throw new RuntimeException("Could not read job groups from " + jobGroupsFile + ".", ex);
    }
    return result;
  }

  /** Writes every student's job groups to the job groups file. */
  private void saveJobGroups() {
    final JSONObject root = new JSONObject();
    for (Student student : accounts.values()) {
      final JSONArray groupsJson = new JSONArray();
      for (JobGroup group : student.getJobGroups()) {
        final JSONArray jobsJson = new JSONArray();
        for (Job job : group.getJobs()) {
          jobsJson.put(jobToJson(job));
        }
        groupsJson.put(new JSONObject().put("name", group.getName()).put("jobs", jobsJson));
      }
      root.put(student.getName(), groupsJson);
    }
    try {
      Files.writeString(jobGroupsFile.toPath(), root.toString(2), StandardCharsets.UTF_8);
    } catch (IOException ex) {
      throw new RuntimeException(ex);
    }
  }

  private static JSONObject jobToJson(Job job) {
    return new JSONObject()
        .put("title", job.getTitle())
        .put("skillsNeeded", new JSONArray(job.getSkillsNeeded()))
        .put("company", job.getCompany())
        .put("date", job.getDate())
        .put("description", job.getDescription())
        .put("locations", job.getLocations())
        .put("salary", job.getSalary())
        .put("url", job.getUrl());
  }

  private Job jobFromJson(JSONObject json) {
    final ArrayList<String> skills = new ArrayList<>();
    final JSONArray skillsJson = json.optJSONArray("skillsNeeded");
    if (skillsJson != null) {
      for (int i = 0; i < skillsJson.length(); i++) {
        skills.add(skillsJson.getString(i));
      }
    }
    return jobFactory.create(
        json.optString("title"),
        skills,
        json.optString("company"),
        json.optString("date"),
        json.optString("description"),
        json.optString("locations"),
        json.optString("salary"),
        json.optString("url"));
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
    saveJobGroups();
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
