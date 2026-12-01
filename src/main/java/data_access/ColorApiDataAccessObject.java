package data_access;

import use_case.generate_palette.GeneratePaletteDataAccessInterface;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * DAO that gets colour schemes from The Color API (https://www.thecolorapi.com).
 * Uses Java's built-in HttpClient, so no extra libraries are needed.
 */
public class ColorApiDataAccessObject implements GeneratePaletteDataAccessInterface {

    private static final String SCHEME_URL = "https://www.thecolorapi.com/scheme";

    // Each colour in the response has "hex": {"value": "#RRGGBB", "clean": "RRGGBB"}
    private static final Pattern CLEAN_HEX = Pattern.compile("\"clean\"\\s*:\\s*\"([0-9A-Fa-f]{6})\"");

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Override
    public List<String> getScheme(String baseColour, String schemeType, int count) {
        final String url = SCHEME_URL
                + "?hex=" + baseColour.substring(1)   // without the '#' (starts from index 1)
                + "&mode=" + URLEncoder.encode(schemeType, StandardCharsets.UTF_8)
                + "&count=" + count
                + "&format=json";
        final HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        try {
            final HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RuntimeException("The Color API returned status " + response.statusCode());
            }
            return parseSchemeColours(response.body());
        }
        catch (IOException ex) {
            throw new RuntimeException("Couldn't reach The Color API", ex);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("The Color API request was interrupted", ex);
        }
    }

    /**
     * Reads the hex codes of the scheme's colours from a /scheme JSON response.
     * Only the "colors" array is read. The "seed" (the base colour that was sent in)
     * also has a "clean" hex code, so it is skipped on purpose.
     *
     * Example response from The Color API (shortened):
     * <pre>{@code
     * {
     *   "mode": "analogic",
     *   "count": "6",
     *   "colors": [
     *
     *     { "hex": { "value": "#1B4D3E", "clean": "1B4D3E" }, "rgb": { ... }, "name": { ... } },
     *     { "hex": { "value": "#2E8B57", "clean": "2E8B57" }, "rgb": { ... }, "name": { ... } },
     *     ...
     *   ],
     *   "seed": { "hex": { "value": "#2E8B57", "clean": "2E8B57" }, ... }
     * }
     * }</pre>
     * For this response the result is ["#1B4D3E", "#2E8B57", ...]. The seed is not included.
     *
     * @param json the response body
     * @return the colours as hex codes like "#FFFFFF", or an empty list if there is no "colors" array
     */
    static List<String> parseSchemeColours(String json) {
        final List<String> colours = new ArrayList<>();
        final int start = json.indexOf("\"colors\"");
        if (start < 0) {
            return colours;
        }
        final int open = json.indexOf('[', start);
        final int close = findMatchingBracket(json, open);
        if (open < 0 || close < 0) {
            return colours;
        }
        final Matcher matcher = CLEAN_HEX.matcher(json.substring(open, close));
        while (matcher.find()) {
            colours.add("#" + matcher.group(1).toUpperCase());
        }
        return colours;
    }

    /**
     * @return the index of the ']' that closes the '[' at {@code open}, or -1
     */
    private static int findMatchingBracket(String json, int open) {
        if (open < 0) {
            return -1;
        }
        int depth = 0;
        boolean inString = false;
        for (int i = open; i < json.length(); i++) {
            final char c = json.charAt(i);
            if (c == '"' && json.charAt(i - 1) != '\\') {
                inString = !inString;
            }
            else if (!inString && c == '[') {
                depth++;
            }
            else if (!inString && c == ']') {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }
        return -1;
    }
}
