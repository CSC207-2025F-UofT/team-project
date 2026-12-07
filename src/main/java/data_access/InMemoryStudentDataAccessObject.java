package data_access;

import entity.Student;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import use_case.add_course.MemoryCourseDataAccessInterface;
import use_case.course_analysis.AnalysisDataAccessInterface;
import use_case.job_grouping.CreateJobGroupDataAccessInterface;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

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

  private static final String COURSE_API_URL =
      "https://api.easi.utoronto.ca/ttb/getCoursesByCodeAndSectionCode/";

  private static final String GEMINI_URL =
      "https://generativelanguage.googleapis.com/v1/models/gemini-3.1-flash-lite:generateContent";

  private final Map<String, Student> users = new HashMap<>();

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
    HttpClient client = HttpClient.newHttpClient();

    String encoded = URLEncoder.encode(courseCode, StandardCharsets.UTF_8);

    HttpRequest request =
            HttpRequest.newBuilder()
                    .uri(URI.create(COURSE_API_URL + encoded))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();

    try {
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      byte[] body = response.body().getBytes(StandardCharsets.UTF_8);
      Document doc =
              DocumentBuilderFactory.newInstance()
                      .newDocumentBuilder()
                      .parse(new ByteArrayInputStream(body));

      NodeList node = doc.getElementsByTagName("description");

      return node.item(0).getTextContent().trim();

    } catch (IOException | InterruptedException | ParserConfigurationException | SAXException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public ArrayList<String> getSkill(String description) {

    Path csvPath = Path.of("adzuna_2000_job_skills.csv");

    HttpClient client = HttpClient.newHttpClient();

    String apiKey = readEnv("API_KEY");
    if (apiKey == null) {
      throw new IllegalStateException("Set API_KEY in the .env file.");
    }

    try {

      List<String> allowed =
              Files.readAllLines(csvPath).stream()
                      .skip(1)
                      .map(line -> line.split(",", -1))
                      .filter(cols -> cols.length > 1)
                      .map(cols -> cols[1].trim())
                      .filter(s -> !s.isEmpty())
                      .distinct()
                      .collect(Collectors.toList());

      String prompt =
              "Here is a description of a course:"
                      + description.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
                      + "Please analyze it and match it to the skills in this list:"
                      + String.join("\n", allowed)
                      + "Format your response precisely as a string of skills separated by a ;, "
                      + "with no spaces between items"
                      + "Each item must be copied exactly as it appears, with no changes to "
                      + "spelling, casing, or punctuation."
                      + "Do not invent items that are not in the CSV, pick at most 3 skills out of "
                      + "any given description,"
                      + "and do not include any other words or symbols in your response other "
                      + "than the specified format.";

      String jsonPayload =
              "{\"contents\":[{\"parts\":[{\"text\":\"" + escapeJson(prompt) + "\"}]}]}";


      HttpRequest request =
              HttpRequest.newBuilder()
                      .uri(URI.create(GEMINI_URL))
                      .header("x-goog-api-key", apiKey)
                      .header("Content-Type", "application/json")
                      .timeout(Duration.ofSeconds(10))
                      .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                      .build();

      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      if (response.statusCode() != 200) {
        throw new RuntimeException(
                "Skill analysis failed (HTTP " + response.statusCode() + "): " + response.body());
      }


      System.out.println(extractText(response.body()));
      return extractText(response.body());

    } catch (IOException e) {
      throw new RuntimeException("Could not reach the skill analysis service.", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException("Skill analysis was interrupted.", e);
    }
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
          if (c < 0x20) {
            sb.append(String.format("\\u%04x", (int) c));
          } else {
            sb.append(c);
          }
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
    try {
      HttpClient client = HttpClient.newHttpClient();
      HttpRequest request =
          HttpRequest.newBuilder().uri(URI.create(COURSE_API_URL + fullCode)).build();
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      int statusCode = response.statusCode();
      return statusCode == 200;
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }
  }
}

