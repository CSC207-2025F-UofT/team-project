package data_access;

import java.util.ArrayList;
import java.util.List;

import entities.Movie;
import use_case.MovieDetail.MovieDetailDataAccessInterface;

public class MovieDetailDataAccessObject implements MovieDetailDataAccessInterface {

    private final GetMovieData getMovieData;

    public MovieDetailDataAccessObject(GetMovieData getMovieData) {
        this.getMovieData = getMovieData;
    }

    @Override
    public Movie getMovieById(int movieID) {
        try {
            String rawJson = getMovieData.get("movie/" + movieID);
            if (rawJson == null || rawJson.isBlank()) {
                return null;
            }

            String title = extractJsonString(rawJson, "title");
            if (title.isBlank()) {
                title = extractJsonString(rawJson, "original_title");
            }
            if (title.isBlank()) {
                title = "Movie #" + movieID;
            }

            int rating = (int) Math.round(extractJsonDouble(rawJson, "vote_average"));
            String description = extractJsonString(rawJson, "overview");
            String releaseDate = extractJsonString(rawJson, "release_date");
            String posterPath = extractJsonString(rawJson, "poster_path");

            return new Movie(
                    title,
                    rating,
                    description,
                    releaseDate,
                    movieID,
                    posterPath
            );
        } catch (Exception e) {
            return null;
        }
    }

    public List<Movie> getSimilarMovies(int movieID) {
        List<Movie> similarMovies = new ArrayList<>();
        try {
            String similarJson = getMovieData.get("movie/" + movieID + "/similar?language=en-US&page=1");
            if (similarJson == null || similarJson.isBlank()) {
                return similarMovies;
            }

            List<String> items = extractResultObjects(similarJson, 2);
            for (String itemJson : items) {
                int simId = (int) Math.round(extractJsonDouble(itemJson, "id"));
                String simTitle = extractJsonString(itemJson, "title");
                if (simTitle.isBlank()) {
                    simTitle = extractJsonString(itemJson, "original_title");
                }
                if (simTitle.isBlank()) {
                    simTitle = "Movie #" + simId;
                }

                int simRating = (int) Math.round(extractJsonDouble(itemJson, "vote_average"));
                String simDescription = extractJsonString(itemJson, "overview");
                String simReleaseDate = extractJsonString(itemJson, "release_date");
                String simPosterPath = extractJsonString(itemJson, "poster_path");

                similarMovies.add(new Movie(
                        simTitle,
                        simRating,
                        simDescription,
                        simReleaseDate,
                        simId,
                        simPosterPath
                ));
            }
        } catch (Exception e) {
            // Return whatever valid similar movies were parsed so far
        }
        return similarMovies;
    }

    public String getNetflixUrl(int movieID) {
        try {
            String providerJson = getMovieData.get("movie/" + movieID + "/watch/providers");
            if (providerJson == null || providerJson.isBlank()) {
                return "https://www.netflix.com";
            }

            String regionBlock = extractObjectBlock(providerJson, "CA");
            if (regionBlock.isBlank()) {
                regionBlock = extractObjectBlock(providerJson, "US");
            }
            if (regionBlock.isBlank()) {
                return "https://www.netflix.com";
            }

            String link = extractJsonString(regionBlock, "link");
            return link.isBlank() ? "https://www.netflix.com" : link;
        } catch (Exception e) {
            return "https://www.netflix.com";
        }
    }

    private List<String> extractResultObjects(String json, int maxCount) {
        List<String> result = new ArrayList<>();
        String resultsKey = "\"results\"";
        int keyIndex = json.indexOf(resultsKey);
        if (keyIndex == -1) {
            return result;
        }
        int arrayStart = json.indexOf('[', keyIndex + resultsKey.length());
        if (arrayStart == -1) {
            return result;
        }

        int i = arrayStart + 1;
        boolean inString = false;
        while (i < json.length() && result.size() < maxCount) {
            char c = json.charAt(i);
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                inString = !inString;
                i++;
            } else if (!inString && c == ']') {
                break;
            } else if (!inString && c == '{') {
                String objBlock = readBalancedBlock(json, i, '{', '}');
                if (!objBlock.isEmpty()) {
                    result.add(objBlock);
                    i += objBlock.length();
                } else {
                    break;
                }
            } else {
                i++;
            }
        }
        return result;
    }

    private String extractObjectBlock(String json, String key) {
        String pattern = "\"" + key + "\"";
        int searchFrom = 0;
        while (searchFrom < json.length()) {
            int keyIndex = json.indexOf(pattern, searchFrom);
            if (keyIndex == -1) {
                return "";
            }
            int colonIndex = json.indexOf(':', keyIndex + pattern.length());
            if (colonIndex == -1) {
                return "";
            }
            int i = colonIndex + 1;
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) {
                i++;
            }
            if (i < json.length() && json.charAt(i) == '{') {
                return readBalancedBlock(json, i, '{', '}');
            }
            searchFrom = keyIndex + pattern.length();
        }
        return "";
    }

    private String readBalancedBlock(String json, int startIndex, char openChar, char closeChar) {
        int depth = 0;
        boolean inString = false;
        for (int i = startIndex; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                inString = !inString;
            } else if (!inString) {
                if (c == openChar) {
                    depth++;
                } else if (c == closeChar) {
                    depth--;
                    if (depth == 0) {
                        return json.substring(startIndex, i + 1);
                    }
                }
            }
        }
        return "";
    }

    private String extractJsonString(String json, String key) {
        String pattern = "\"" + key + "\"";
        int keyIndex = json.indexOf(pattern);
        if (keyIndex == -1) {
            return "";
        }
        int colonIndex = json.indexOf(':', keyIndex + pattern.length());
        if (colonIndex == -1) {
            return "";
        }

        int i = colonIndex + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) {
            i++;
        }
        if (i >= json.length()) {
            return "";
        }
        if (json.startsWith("null", i)) {
            return "";
        }
        if (json.charAt(i) != '"') {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        i++;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char next = json.charAt(i + 1);
                if (next == '"') {
                    sb.append('"');
                    i += 2;
                } else if (next == '\\') {
                    sb.append('\\');
                    i += 2;
                } else if (next == 'n') {
                    sb.append('\n');
                    i += 2;
                } else if (next == 'r') {
                    sb.append('\r');
                    i += 2;
                } else if (next == 't') {
                    sb.append('\t');
                    i += 2;
                } else {
                    sb.append(next);
                    i += 2;
                }
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    private double extractJsonDouble(String json, String key) {
        String pattern = "\"" + key + "\"";
        int keyIndex = json.indexOf(pattern);
        if (keyIndex == -1) {
            return 0.0;
        }
        int colonIndex = json.indexOf(':', keyIndex + pattern.length());
        if (colonIndex == -1) {
            return 0.0;
        }

        int i = colonIndex + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) {
            i++;
        }
        if (i >= json.length() || json.startsWith("null", i)) {
            return 0.0;
        }

        int start = i;
        while (i < json.length()) {
            char c = json.charAt(i);
            if ((c >= '0' && c <= '9') || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') {
                i++;
            } else {
                break;
            }
        }
        try {
            return Double.parseDouble(json.substring(start, i));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}

