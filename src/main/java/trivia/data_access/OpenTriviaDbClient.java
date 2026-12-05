package trivia.data_access;

import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import trivia.entity.Question;
import trivia.use_case.generate_quiz.TriviaCategory;
import trivia.use_case.generate_quiz.TriviaQuestionSource;
import trivia.use_case.generate_quiz.TriviaSourceException;

/** Adapter: turns Open Trivia DB JSON into the application's Question entities. */
public final class OpenTriviaDbClient implements TriviaQuestionSource {
    private static final String BASE_URL = "https://opentdb.com/";
    private static final int TIMEOUT_SECONDS = 10;
    private static final int HTTP_OK = 200;
    private static final int CODE_SUCCESS = 0;
    private static final int CODE_NO_RESULTS = 1;
    private static final int CODE_RATE_LIMIT = 5;

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
            .build();
    private final Random random;

    public OpenTriviaDbClient() {
        this(new Random());
    }

    public OpenTriviaDbClient(Random random) {
        this.random = random;
    }

    @Override
    public List<TriviaCategory> fetchCategories() throws TriviaSourceException {
        JSONArray array = get(BASE_URL + "api_category.php").getJSONArray("trivia_categories");
        List<TriviaCategory> categories = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject category = array.getJSONObject(i);
            categories.add(new TriviaCategory(category.getInt("id"), category.getString("name")));
        }
        return categories;
    }

    @Override
    public List<Question> fetchQuestions(int amount, Integer categoryId, String difficulty)
            throws TriviaSourceException {
        StringBuilder url = new StringBuilder(BASE_URL)
                .append("api.php?type=multiple&encode=url3986&amount=")
                .append(amount);
        if (categoryId != null) {
            url.append("&category=").append(categoryId);
        }
        if (difficulty != null) {
            url.append("&difficulty=").append(difficulty);
        }

        JSONObject body = get(url.toString());
        int code = body.getInt("response_code");
        if (code == CODE_NO_RESULTS) {
            throw new TriviaSourceException("Not enough questions.", true);
        }
        if (code == CODE_RATE_LIMIT) {
            throw new TriviaSourceException(
                    "Too many requests; wait 5 seconds and try again.", false);
        }
        if (code != CODE_SUCCESS) {
            throw new TriviaSourceException("Open Trivia DB error code " + code + ".", false);
        }

        JSONArray results = body.getJSONArray("results");
        List<Question> questions = new ArrayList<>();
        for (int i = 0; i < results.length(); i++) {
            questions.add(toQuestion(results.getJSONObject(i)));
        }
        return questions;
    }

    /**
     * OpenTDB gives one correct and three incorrect answers;
     * put the correct one in a random slot.
     */
    private Question toQuestion(JSONObject result) {
        List<String> choices = new ArrayList<>();
        JSONArray wrong = result.getJSONArray("incorrect_answers");
        for (int j = 0; j < wrong.length(); j++) {
            choices.add(decode(wrong.getString(j)));
        }
        int correctIndex = random.nextInt(choices.size() + 1);
        choices.add(correctIndex, decode(result.getString("correct_answer")));
        return new Question(decode(result.getString("question")), choices, correctIndex);
    }

    private static String decode(String text) {
        return URLDecoder.decode(text, StandardCharsets.UTF_8);
    }

    private JSONObject get(String url) throws TriviaSourceException {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
                    .GET()
                    .build();
            HttpResponse<String> response =
                    http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != HTTP_OK) {
                throw new TriviaSourceException("HTTP " + response.statusCode(), false);
            }
            return new JSONObject(response.body());
        } catch (IOException | JSONException ex) {
            throw new TriviaSourceException(ex.getMessage(), false);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new TriviaSourceException("Interrupted.", false);
        }
    }
}
