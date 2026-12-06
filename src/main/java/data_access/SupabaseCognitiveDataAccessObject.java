package data_access;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import entities.CognitiveData;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import use_case.MemoryTest.CognitiveTestDataAccessInterface;
import use_case.TestSelection.TestSelectionDataAccessInterface;
import use_case.add_mood.MoodDataAccessInterface;
import use_case.add_productivity.ProductivityDataAccessInterface;
import use_case.resercher_data_fetch.ResearcherDataFetchDataAccessInterface;
import use_case.researcher_graph_stats.ResearcherGraphDataAccessInterface;
import use_case.view_graph.ViewGraphDataAccessInterface;


public class SupabaseCognitiveDataAccessObject implements MoodDataAccessInterface, ProductivityDataAccessInterface, CognitiveTestDataAccessInterface,
        TestSelectionDataAccessInterface, ViewGraphDataAccessInterface,
        ResearcherDataFetchDataAccessInterface, ResearcherGraphDataAccessInterface {

    private static final String BASE_URL =
            "https://lycetkmgbgkdgcbxhezw.supabase.co/rest/v1/CogSci";
    /**
     * The two cognitive test types a row can hold.
     */
    public static final String ATTENTION = "Attention";
    public static final String MEMORY = "Memory";
    /**
     * Name of the CogSci column that says which test the score belongs to.
     */
    private static final String TEST_TYPE_COLUMN = "test";
    private final OkHttpClient client = new OkHttpClient();
    private static final String API_KEY = "sb_publishable_0dPA21pu1aHGE195Aw8YVw_lm45wA_b";
    private static final MediaType JSON = MediaType.get("application/json");
    // MediaType says what format the body is in. "application/json" tells Supabase to read it as JSON.

    @Override
    public List<CognitiveData> fetchAll() {
        final HttpUrl url = HttpUrl.parse(BASE_URL).newBuilder()
                .addQueryParameter("select", "*") // select all cols and the format is "date": "2026-11-24", "mood": "happy", ...
                .addQueryParameter("order", "date.asc")
                .build();
        return fetch(url);
    }

    @Override
    public List<CognitiveData> fetchByUsername(String username) {
        final HttpUrl url = HttpUrl.parse(BASE_URL).newBuilder()
                .addQueryParameter("select", "*")
                .addQueryParameter("order", "date.asc")
                .addQueryParameter("username", "eq." + username)
                .build();
        return fetch(url);
    }

    @Override
    public void updateProductivity(String username, LocalDate date, Double productivity) {
        // upsert makes it so a row in supabase is created if non exists. this means regardless of whether the user did the test already or not, data can be saved.
        upsert(username, date, new JSONObject().put("productivity", productivity));

    }

    @Override
    public void updateMood(String username, LocalDate date, String mood) {
        upsert(username, date, new JSONObject().put("mood", mood));

    }

    /**
     * Creates or updates the data that will be saved in Supabase. (this is why it's called upsert; update, insert)
     * after doing tests and inputting mood and productivity, no CognitiveData object is created. objects of this class is only created when we fetch existing data from supabase.
     * If user performed cognitive test: String username, LocalDate date, String testType, double score is saved
     * If user inputs only their mood and productivity, only these two are saved.
     * <p>
     * These comments are so I could understand the code cause I got very confused T_T
     */
    private void upsert(String username, LocalDate date, JSONObject fields) {

        // fields already holds the values to save, e.g. {"mood": "happy"}.
        // Add the username and date, which together say which row they belong to.
        fields.put("username", username);
        // JSON has no date type (only strings, numbers, booleans, null, arrays, objects), so a date is sent as text.
        // LocalDate.toString() gives "2026-11-24", which the database can read as a date.
        // (org.json would also turn a LocalDate into this text, but toString() makes it explicit.)
        fields.put("date", date.toString());

        // A conflict is when the table already has a row with the same username AND date.
        // on_conflict tells Supabase which columns to compare. It is a Supabase URL option, not a Java keyword.
        // These columns need a UNIQUE (username, date) constraint in the table, or the request fails.
        // The URL becomes .../CogSci?on_conflict=username,date (the comma may be URL-encoded).
        final HttpUrl url = HttpUrl.parse(BASE_URL).newBuilder()
                .addQueryParameter("on_conflict", "username,date")
                .build();

        // each save needs a new request: a Request is one message to the server, with its own data.
        // The OkHttpClient that sends the messages is reused.
        // Headers: apikey identifies our app to Supabase.
        //   merge-duplicates = if the row exists, update only the columns we send (otherwise insert a new row).
        //   return=minimal   = do not send the saved row back.
        // post(...) and get(...) are 2 ways to call an api. get is like "Give me data". This is used in the fetch() method.
        // post is like  "Here is some data". Change the api/database with it. This is used in the upsert() method.
        final Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", API_KEY)
                .addHeader("Prefer", "resolution=merge-duplicates,return=minimal")
                .post(RequestBody.create(fields.toString(), JSON))
                .build();

        // Building the request does not send it. execute() sends it and waits for the answer.
        // try (...) closes the response automatically, even if an error is thrown.
        // isSuccessful() is true for status codes 200-299. Otherwise, throw an error with the reply from Supabase.
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                final String body = response.body() != null ? response.body().string() : "";
                throw new RuntimeException("HTTP " + response.code() + ": " + body);
            }
        }
        // IOException means the request could not be completed, e.g. there is no internet connection.
        catch (IOException ex) {
            throw new RuntimeException("Failed to save cognitive data", ex);
            // if we had just entered ex, it would be the original error (its text would be used as the message)
        }
    }

    private List<CognitiveData> fetch(HttpUrl url) {
        final Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", API_KEY)
                .addHeader("Accept", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            final String body = response.body() != null ? response.body().string() : "[]";

            if (!response.isSuccessful()) {
                throw new RuntimeException("HTTP " + response.code() + ": " + body);
            }

            final JSONArray rows = new JSONArray(body);
            final List<CognitiveData> result = new ArrayList<>();

            for (int i = 0; i < rows.length(); i++) {
                result.add(toEntity(rows.getJSONObject(i)));
            }
            return result;
        } catch (IOException | JSONException ex) {
            throw new RuntimeException("Failed to fetch cognitive data: " + ex.getMessage(), ex);
        }
    }

    private CognitiveData toEntity(JSONObject row) throws JSONException {
        // Tolerate both "2026-11-24" and "2026-11-24T00:00:00" style values.
        final String rawDate = row.getString("date");
        final LocalDate date = LocalDate.parse(rawDate.substring(0, 10));
        final String rawType = row.optString(TEST_TYPE_COLUMN, "");
        final String testType = rawType.trim().isEmpty() ? "blank" : toTestType(rawType);

        return new CognitiveData.CogBuilder(date)
                .mood(row.optString("mood", "none"))
                .productivityRating(row.optDouble("productivity", 0.0))
                .cogTest(testType, row.optDouble("score", 0.0))
                .build();
    }

    /**
     * Converts the stored test type to "Attention" or "Memory" (case-insensitive).
     *
     * @param raw the value stored in the table
     * @return {@link #ATTENTION} or {@link #MEMORY}
     * @throws JSONException if the value is neither
     */
    static String toTestType(String raw) throws JSONException {
        final String cleaned = raw.trim();
        if (cleaned.equalsIgnoreCase(ATTENTION)) {
            return ATTENTION;
        }
        if (cleaned.equalsIgnoreCase(MEMORY)) {
            return MEMORY;
        }
        throw new JSONException("Unknown test type '" + raw + "' in column '" + TEST_TYPE_COLUMN
                + "' (expected " + ATTENTION + " or " + MEMORY + ")");
    }

    @Override
    public void saveUserAttemptTest(String username, boolean doneTest, String testType, double score) {
        if (doneTest) {
            upsert(username, LocalDate.now(), new JSONObject()
                    .put(TEST_TYPE_COLUMN, toTestType(testType))
                    .put("score", score));
        }
    }

    @Override
    // checks if user has done any test (so a user can do either an attention or memory test in one day)
    public boolean hasUserDoneTest(String username) {
        for (CognitiveData entry : fetchByUsername(username)) {
            if (entry.getDate().equals(LocalDate.now()) && !"blank".equals(entry.getCogTestType())) {
                return true;
            }
        }
        return false;
    }
}