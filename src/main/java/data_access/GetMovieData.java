
package data_access;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

/**
 * The main class which makes the relevant API calls to the TMDB database based on each use case's relevant
 * API url required
 */

public class GetMovieData {

    private static final String BASE_URL =
            "https://api.themoviedb.org/3/";

    private final OkHttpClient client;
    private final String token;

    public GetMovieData(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException(
                    "TMDB token is missing");
        }

        this.client = new OkHttpClient();
        this.token = token;
    }

    /**
     * Creates an API request based on endpoint URL and returns the relevant String data retrieved
     * @param endpoint the relevant API call end url
     */
    public String get(String endpoint) throws IOException {

        String url = BASE_URL + endpoint;

        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("accept", "application/json")
                .addHeader("Authorization", "Bearer " + token)
                .build();

        return executeRequest(request);
    }

    /**
     * Returns the String representation of the JSON retrieved from the API call made
     * @param request the API request
     */
    private String executeRequest(Request request)
            throws IOException {

        try (Response response =
                     client.newCall(request).execute()) {

            if (!response.isSuccessful()) {
                throw new IOException(
                        "API request failed: " + response.code());
            }

            if (response.body() == null) {
                throw new IOException("Empty response body");
            }

            return response.body().string();
        }
    }
}
