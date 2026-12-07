
package data_access;

import entities.FilmFeedback;
import use_case.CommentsAndRatings.CommentsAndRatingsDataAccessInterface;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

/**
 * Retrieves and parses movie reviews from the TMDB API.
 */
public class CommentsAndRatingsDataAccessObject
        implements CommentsAndRatingsDataAccessInterface {

    /**
     * The TMDB API client used to retrieve movie reviews.
     */
    private final GetMovieData movieData;

    /**
     * Creates a CommentsAndRatingsDataAccessObject with the API client.
     *
     * @param apiClient the TMDB API client used to request reviews
     */
    public CommentsAndRatingsDataAccessObject(final GetMovieData apiClient) {
        this.movieData = apiClient;
    }

    /**
     * Retrieves reviews for the specified movie.
     *
     * @param movieId the TMDB ID of the selected movie
     * @return the reviews of the selected movie
     * @throws IOException if the request fails or cannot be parsed
     */
    @Override
    public List<FilmFeedback> getCommentsAndRatings(final int movieId)
            throws IOException {

        // Get JSON from TMDB
        String json = movieData.get("movie/" + movieId + "/reviews");

        List<FilmFeedback> reviews = new ArrayList<>();

        try {
            JSONObject response = new JSONObject(json);
            JSONArray results = response.getJSONArray("results");

            // Read each review
            for (int i = 0; i < results.length(); i++) {
                JSONObject review = results.getJSONObject(i);

                String author = review.getString("author");
                String content = review.getString("content");

                JSONObject authorDetails =
                        review.optJSONObject("author_details");

                Double rating = null;

                if (authorDetails != null
                        && !authorDetails.isNull("rating")) {
                    rating = authorDetails.getDouble("rating");
                }

                // Create FilmFeedback object
                FilmFeedback movieReview =
                        new FilmFeedback(author, content, rating);

                reviews.add(movieReview);
            }
        } catch (JSONException e) {
            throw new IOException("Failed to parse reviews", e);
        }
        return reviews;
    }
}
