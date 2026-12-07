package data_access;

import entity.JobPosting;
import entity.WorkArrangement;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.parser.Parser;

/** Converts service-specific JSON and encoded HTML to canonical plain job snapshots. */
final class GreenhouseJobMapper {
  List<JobPosting> parse(String body, JobBoard board) {
    JSONArray posts = new JSONObject(body).getJSONArray("jobs");
    List<JobPosting> jobs = new ArrayList<>();
    for (int index = 0; index < posts.length(); index++) {
      JSONObject post = posts.getJSONObject(index);
      String id = post.get("id").toString();
      if (!id.matches("[0-9]+")) {
        throw new IllegalArgumentException("Invalid job ID.");
      }
      String url = post.getString("absolute_url");
      URI uri = URI.create(url);
      if (uri.getHost() == null
          || !("https".equalsIgnoreCase(uri.getScheme())
              || "http".equalsIgnoreCase(uri.getScheme()))) {
        throw new IllegalArgumentException("Invalid application URL.");
      }
      String location = "";
      if (post.has("location") && !post.isNull("location")) {
        location = optionalText(post.getJSONObject("location"), "name");
      }
      String title = post.getString("title");
      String description = plainText(optionalText(post, "content"));
      WorkArrangement mode = arrangement(location);
      Set<WorkArrangement> modes =
          mode == WorkArrangement.UNKNOWN
              ? WorkArrangementDetector.detect(title, location, description)
              : Set.of(mode);
      jobs.add(
          new JobPosting.Builder("greenhouse", board.getToken(), id)
              .title(title)
              .company(board.getCompany())
              .location(postingLocation(post, location, modes))
              .workArrangements(modes)
              .descriptionText(description)
              .applicationUrl(url)
              .build());
    }
    return jobs;
  }

  private static WorkArrangement arrangement(String label) {
    switch (label.strip().toLowerCase(Locale.ROOT)) {
      case "in-office":
      case "in office":
      case "on-site":
      case "on site":
      case "onsite":
        return WorkArrangement.ONSITE;
      case "remote":
        return WorkArrangement.REMOTE;
      case "hybrid":
        return WorkArrangement.HYBRID;
      default:
        return WorkArrangement.UNKNOWN;
    }
  }

  private static String postingLocation(JSONObject post, String label, Set<WorkArrangement> modes) {
    if (!label.isBlank() && arrangement(label) == WorkArrangement.UNKNOWN) {
      return label;
    }
    Set<String> places = new LinkedHashSet<>();
    for (Object item : post.optJSONArray("metadata", new JSONArray())) {
      if (item instanceof JSONObject) {
        JSONObject field = (JSONObject) item;
        if ("Job Posting Location".equalsIgnoreCase(field.optString("name"))) {
          Object value = field.opt("value");
          if (value instanceof JSONArray) {
            ((JSONArray) value).forEach(place -> addPlace(places, place));
          } else {
            addPlace(places, value);
          }
        }
      }
    }
    if (places.isEmpty() && !modes.isEmpty() && !modes.contains(WorkArrangement.REMOTE)) {
      for (Object office : post.optJSONArray("offices", new JSONArray())) {
        if (office instanceof JSONObject) {
          addPlace(places, ((JSONObject) office).opt("location"));
        }
      }
    }
    if (places.isEmpty()) {
      return label;
    }
    String geography = String.join(" / ", places);
    return label.isBlank() ? geography : geography + " (" + label.strip() + ")";
  }

  private static void addPlace(Set<String> places, Object value) {
    if (value instanceof String) {
      String place = ((String) value).strip();
      if (!place.isEmpty() && arrangement(place) == WorkArrangement.UNKNOWN) {
        places.add(place);
      }
    }
  }

  private String optionalText(JSONObject object, String key) {
    return object.has(key) && !object.isNull(key) ? object.getString(key) : "";
  }

  private String plainText(String html) {
    // The API can encode markup as HTML entities, including a second escaped layer.
    String decoded = Parser.unescapeEntities(Parser.unescapeEntities(html, false), false);
    Document document = Jsoup.parse(decoded);
    document.select("script, style").remove();
    return document.text();
  }
}
