package data_access;

import entity.Student;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;
import use_case.job_grouping.CreateJobGroupDataAccessInterface;
import use_case.course_analysis.AnalysisDataAccessInterface;
import use_case.add_course.MemoryCourseDataAccessInterface;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import java.time.Duration;

import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.xml.sax.SAXException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.NodeList;
import org.w3c.dom.Document;
import java.io.ByteArrayInputStream;
import java.util.stream.Collectors;

/**
 * In-memory implementation of the DAO for storing user data. This implementation does NOT persist
 * data between runs of the program.
 */
public class InMemoryStudentDataAccessObject
    implements SignupUserDataAccessInterface,
        LoginUserDataAccessInterface,
        LogoutUserDataAccessInterface,
        CreateJobGroupDataAccessInterface,
        AnalysisDataAccessInterface,
        MemoryCourseDataAccessInterface {

  private static final String GEMINI_URL =
      "https://generativelanguage.googleapis.com/v1/models/gemini-3.1-flash-lite:generateContent";

  /** CSV of the job skills that course descriptions are matched against. */
  private static final String SKILLS_CSV = "adzuna_2000_job_skills.csv";

  private final Map<String, Student> users = new HashMap<>();

  /** Skills from the CSV keyed by lowercase name; loaded on first use. */
  private Map<String, String> skillList;

  private String currentUsername;

  @Override
  public boolean existsByName(String identifier) {
    return users.containsKey(identifier);
  }

  @Override
  public void save(Student student) {
    users.put(student.getName(), student);
  }

  @Override
  public Student get(String username) {
    return users.get(username);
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
  public String getCourseDescription(String courseCode) {
    String BASE_URL = "https://api.easi.utoronto.ca/ttb/getCoursesByCodeAndSectionCode/";

    HttpClient client = HttpClient.newHttpClient();

    String encoded = URLEncoder.encode(courseCode, StandardCharsets.UTF_8);

    HttpRequest request =
        HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + encoded))
            .timeout(Duration.ofSeconds(10))
            .GET()
            .build();

    try {
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      Document doc =
          DocumentBuilderFactory.newInstance()
              .newDocumentBuilder()
              .parse(new ByteArrayInputStream(response.body().getBytes(StandardCharsets.UTF_8)));

      NodeList node = doc.getElementsByTagName("description");

      return node.item(0).getTextContent().trim();

    } catch (IOException | InterruptedException | ParserConfigurationException | SAXException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public List<String> getSkill(String description) {
    final Map<String, String> skillsByLowerName = loadSkillList();

    final String prompt =
        "Below is a university course description followed by a list of job skills. "
            + "Choose the skills from the list that a student who completed this course would "
            + "have. Only use skills that appear in the list, spelled exactly as written. "
            + "Respond with only a JSON array of strings, for example [\"Python\", \"SQL\"]. "
            + "Respond with [] if none apply.\n\n"
            + "Course description:\n"
            + description
            + "\n\nSkills:\n"
            + String.join("\n", skillsByLowerName.values());

    final JSONObject payload =
        new JSONObject()
            .put(
                "contents",
                new JSONArray()
                    .put(
                        new JSONObject()
                            .put("parts", new JSONArray().put(new JSONObject().put("text", prompt)))));

    final String apiKey = readEnv("API_KEY");
    if (apiKey == null) {
      throw new IllegalStateException("Set API_KEY in the .env file.");
    }

    final HttpRequest request =
        HttpRequest.newBuilder()
            .uri(URI.create(GEMINI_URL))
            .header("x-goog-api-key", apiKey)
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(30))
            .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
            .build();

    final HttpResponse<String> response;
    try {
      response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    } catch (IOException e) {
      throw new RuntimeException("Could not reach the skill analysis service.", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException("Skill analysis was interrupted.", e);
    }
    if (response.statusCode() != 200) {
      throw new RuntimeException(
          "Skill analysis failed (HTTP " + response.statusCode() + "): " + response.body());
    }

    final List<String> skills = new ArrayList<>();
    try {
      final String answer =
          new JSONObject(response.body())
              .getJSONArray("candidates")
              .getJSONObject(0)
              .getJSONObject("content")
              .getJSONArray("parts")
              .getJSONObject(0)
              .getString("text");
      // The model may wrap the array in a code block, so only parse from the first [ to the last ].
      final int open = answer.indexOf('[');
      final int close = answer.lastIndexOf(']');
      if (open < 0 || close < open) {
        return skills;
      }
      final JSONArray chosen = new JSONArray(answer.substring(open, close + 1));
      for (int i = 0; i < chosen.length(); i++) {
        // Keep only skills that are really in the CSV, using the CSV's spelling.
        final String skill = skillsByLowerName.get(chosen.optString(i).trim().toLowerCase(Locale.ROOT));
        if (skill != null && !skills.contains(skill)) {
          skills.add(skill);
        }
      }
    } catch (JSONException e) {
      throw new RuntimeException("Skill analysis returned an unexpected response.", e);
    }
    return skills;
  }

  /**
   * Returns the skills listed in the skills CSV file, loading them the first time this is called.
   *
   * @return the skills keyed by their lowercase name, in file order
   */
  private Map<String, String> loadSkillList() {
    if (skillList == null) {
      final Map<String, String> loaded = new LinkedHashMap<>();
      try {
        final List<String> lines = Files.readAllLines(Path.of(SKILLS_CSV), StandardCharsets.UTF_8);
        // Skip the header row; the skill name is the second column.
        for (String line : lines.subList(1, lines.size())) {
          final String[] columns = line.split(",", 3);
          if (columns.length >= 2 && !columns[1].isBlank()) {
            final String skill = columns[1].trim();
            loaded.putIfAbsent(skill.toLowerCase(Locale.ROOT), skill);
          }
        }
      } catch (IOException e) {
        throw new RuntimeException("Could not read the skills list from " + SKILLS_CSV + ".", e);
      }
      skillList = loaded;
    }
    return skillList;
  }

  private static String escapeJson(String s) {
    StringBuilder sb = new StringBuilder();
    for (char c : s.toCharArray()) {
      switch (c) {
        case '\\' -> sb.append("\\\\");
        case '"' -> sb.append("\\\"");
        case '\n' -> sb.append("\\n");
        case '\r' -> sb.append("\\r");
        case '\t' -> sb.append("\\t");
        default -> {
          if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
          else sb.append(c);
        }
      }
    }
    return sb.toString();
  }

  private static ArrayList<String> extractText(String body) {
    String marker = "\"text\": \"";
    int start = body.indexOf(marker);
    if (start < 0) {
      throw new RuntimeException("No text in response: " + body);
    }
    start += marker.length();
    int end = body.indexOf('"', start);

    String raw = body.substring(start, end).trim();
    ArrayList<String> skills = new ArrayList<>();
    for (String item : raw.split(";")) {
      String trimmed = item.trim();
      if (!trimmed.isEmpty()) {
        skills.add(trimmed);
      }
    }
    return skills;
  }

  /**
   * Reads a value from the .env file in the working directory (lines of the form NAME=value).
   *
   * @param name the variable name
   * @return the value, or null if the file or variable is missing
   */
  private static String readEnv(String name) {
    String prefix = name + "=";
    try {
      return Files.readAllLines(Path.of(".env"), StandardCharsets.UTF_8).stream()
        .map(String::trim)
        .filter(line -> line.startsWith(prefix))
        .map(line -> line.substring(prefix.length()).trim().replace("\"", ""))
        .filter(value -> !value.isEmpty())
        .findFirst()
        .orElse(null);
    } catch (IOException e) {
      return null;
    }
  }

  @Override
  public String findFullCode(String courseCode) {
    if (courseCode.endsWith("H1") || courseCode.endsWith("Y1")) {
      if (courseExists(courseCode)) {
        return courseCode;
      } else {
        return null;
      }
    }
    String halfYearCode = courseCode + "H1";
    if (courseExists(halfYearCode)) {
      return halfYearCode;
    }
    String fullYearCode = courseCode + "Y1";
    if (courseExists(fullYearCode)) {
      return fullYearCode;
    }
    return null;
  }

  private boolean courseExists(String fullCode) {
    String BASE_URL =
            "https://api.easi.utoronto.ca/ttb/getCoursesByCodeAndSectionCode/";
    try {
      HttpClient client = HttpClient.newHttpClient();
      HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL + fullCode)).build();
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      int statusCode = response.statusCode();
      return statusCode == 200;
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }
  }
}

