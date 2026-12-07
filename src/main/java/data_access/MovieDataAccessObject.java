package data_access;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.Search.SearchMovieDataAccessInterface;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * A Movie Data Access Object which retrieves
 * relevant movie details from a movie title input from making
 * an API call
 */

public class MovieDataAccessObject implements SearchMovieDataAccessInterface {

    /**
     * Takes a movie title as an input and returns a
     * list of movies with a similar title, with their
     * relevant information from the API call
     * @param movieTitle the movie title
     * @return List<Movie>
     */
    @Override
    public List<String[]> getMovie(final String movieTitle) {
        GetMovieData data = new GetMovieData(
                System.getenv("TMDB_ACCESS_TOKEN"));
        try {
            String jsonResponse = data.get(
                    "search/movie?query=" + movieTitle
                            + "&include_adult=false&language=en-US&page=1");
            JSONObject responseJSONobject = new JSONObject(jsonResponse);
            JSONArray results = responseJSONobject.getJSONArray("results");

            List<String[]> movies = new ArrayList<>();

            for (int i = 0; i < results.length(); i++) {
                if (results.getJSONObject(i).isNull("poster_path")) {
                    movies.add(createMovie(results, i, ""));

                } else {
                    movies.add(createMovie(results,
                            i,
                            results.getJSONObject(i).getString("poster_path")));
                }
            }
            return movies;

        } catch (IOException e) {
            System.out.println("Failed to retrieve movie data.");
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Extracted method, to help return a new Movie object,
     * from taking the relevant information from the
     * returned API JSON data
     * @param results the JSON data from the "results"
     *                key returned from the API JSON file
     * @param i index
     * @param posterPath the poster path URL
     * @return a new Movie object
     */
    @NotNull
    private static String[] createMovie(final JSONArray results,
                                        final int i,
                                        final String posterPath) {
        return new String[]{
                results.getJSONObject(i).getString("title"),
                results.getJSONObject(i).getString("overview"),
                results.getJSONObject(i).getString("release_date"),
                String.valueOf(results.getJSONObject(i).getInt("id")),
                posterPath};
    }
}
