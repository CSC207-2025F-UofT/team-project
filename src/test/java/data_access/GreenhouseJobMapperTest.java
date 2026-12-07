package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.JobPosting;
import entity.WorkArrangement;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Checks office fallbacks without contacting Greenhouse. */
class GreenhouseJobMapperTest {
  @ParameterizedTest
  @CsvSource({
    "'', on-site, ONSITE, Toronto",
    "'', hybrid, HYBRID, Toronto",
    "'', remote, REMOTE, ''",
    "Montreal, on-site, ONSITE, Montreal"
  })
  void usesOfficeOnlyWhenAppropriate(
      String label, String descriptionMode, WorkArrangement expectedMode, String expectedLocation) {
    JSONObject post =
        new JSONObject()
            .put("id", 1)
            .put("title", "Software Intern")
            .put("absolute_url", "https://example.com/jobs/1")
            .put("content", "This role is " + descriptionMode + ". Java required.")
            .put("offices", new JSONArray().put(new JSONObject().put("location", "Toronto")));
    if (!label.isEmpty()) {
      post.put("location", new JSONObject().put("name", label));
    }
    String body = new JSONObject().put("jobs", new JSONArray().put(post)).toString();
    JobPosting job = new GreenhouseJobMapper().parse(body, new JobBoard("test", "Test")).get(0);

    assertEquals(expectedMode, job.getWorkArrangement());
    assertEquals(expectedLocation, job.getLocation());
  }
}
