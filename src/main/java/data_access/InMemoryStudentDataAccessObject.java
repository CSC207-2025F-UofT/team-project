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
import java.util.HashMap;
import java.util.Map;

import java.time.Duration;

import java.io.IOException;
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
  public String getSkill(String description) {

    String BASE_URL =
        "https://generativelanguage.googleapis.com/v1/models/gemini-3.1-flash-lite:generateContent";

    HttpClient client = HttpClient.newHttpClient();

    String safePrompt =
        description.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");

    String jsonPayload =
        String.format(
            "{%n"
                + "  \"contents\": [{%n"
                + "    \"parts\": [{%n"
                + "      \"text\": \"%s\"%n"
                + "    }]%n"
                + "  }]%n"
                + "}%n",
            safePrompt);

    String apiKey = readEnv("API_KEY");
    if (apiKey == null) {
      throw new IllegalStateException("Set API_KEY in the .env file.");
    }

    HttpRequest request =
        HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL))
            .header("x-goog-api-key", apiKey)
            .header("Content-Type", "application/json")
            .timeout(Duration.ofSeconds(10))
            .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
            .build();

    try {
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      return response.body();
    } catch (IOException | InterruptedException e) {
      throw new RuntimeException(e);
    }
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

