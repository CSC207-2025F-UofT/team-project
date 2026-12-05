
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
 * Retrieves and parses movie reviews from the TMDB API
 *
 */
public class CommentsAndRatingsDataAccessObject implements CommentsAndRatingsDataAccessInterface {
    private final GetMovieData movieData;

    /**
     * Creates a CommentsAndRatingsDataAccessObject with the dependencies required for its operation
     * @param movieData the TMDB API client used to request views
     */
    public CommentsAndRatingsDataAccessObject(GetMovieData movieData) {
        this.movieData = movieData;
    }

    /**
     * Retrieves reviews for the specified views
     * @param movieId the TMDB ID of the selected movies
     * @return the reviews of the selected movie
     * @throws IOException if the API request fails or its response can't be parsed
     */
    @Override
    public List<FilmFeedback> getCommentsAndRatings(int movieId) throws IOException {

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
