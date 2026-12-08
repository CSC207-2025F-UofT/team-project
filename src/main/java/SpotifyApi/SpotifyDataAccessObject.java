package SpotifyApi;

import DataAccess.SpotifyDataAccessInterface;
import UseCases.Core.MusicProfile;
import UseCases.SpotifyAuthorization.SpotifyAuthTokens;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class SpotifyDataAccessObject implements SpotifyDataAccessInterface {
    private static final String SCOPES = "user-read-private user-top-read";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(20);
    private static final Duration AUTH_ATTEMPT_TTL = Duration.ofMinutes(10);

    private final SpotifyConfig config;
    private final HttpClient httpClient;
    private final URI accountsBaseUri;
    private final URI apiBaseUri;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, AuthorizationAttempt> authorizationAttempts = new HashMap<>();

    public SpotifyDataAccessObject(SpotifyConfig config) {
        this(config, HttpClient.newHttpClient(),
                URI.create("https://accounts.spotify.com"),
                URI.create("https://api.spotify.com"), Clock.systemUTC());
    }

    SpotifyDataAccessObject(
            SpotifyConfig config, HttpClient httpClient, URI accountsBaseUri, URI apiBaseUri, Clock clock) {
        this.config = Objects.requireNonNull(config, "Spotify configuration is required.");
        this.httpClient = Objects.requireNonNull(httpClient, "HTTP client is required.");
        this.accountsBaseUri = Objects.requireNonNull(accountsBaseUri, "Spotify accounts URI is required.");
        this.apiBaseUri = Objects.requireNonNull(apiBaseUri, "Spotify API URI is required.");
        this.clock = Objects.requireNonNull(clock, "Clock is required.");
    }

    @Override
    public synchronized String buildAuthorizationUrl(String username, String state) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Application username is required.");
        }
        if (state == null || state.isEmpty()) {
            throw new IllegalArgumentException("OAuth state is required.");
        }

        removeExpiredAuthorizationAttempts();
        byte[] verifierBytes = new byte[64];
        secureRandom.nextBytes(verifierBytes);
        String verifier = Base64.getUrlEncoder().withoutPadding().encodeToString(verifierBytes);
        authorizationAttempts.put(state, new AuthorizationAttempt(
                username, verifier, clock.instant().plus(AUTH_ATTEMPT_TTL)));

        String challenge;
        try {
            byte[] challengeBytes = MessageDigest.getInstance("SHA-256")
                    .digest(verifier.getBytes(StandardCharsets.US_ASCII));
            challenge = Base64.getUrlEncoder().withoutPadding().encodeToString(challengeBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available for Spotify PKCE.", e);
        }

        return accountsBaseUri.resolve("/authorize")
                + "?client_id=" + encode(config.getClientId())
                + "&response_type=code"
                + "&redirect_uri=" + encode(config.getRedirectUri().toString())
                + "&scope=" + encode(SCOPES)
                + "&state=" + encode(state)
                + "&code_challenge_method=S256"
                + "&code_challenge=" + encode(challenge);
    }

    @Override
    public SpotifyAuthTokens exchangeCodeForAccessTokens(String code, String state) {
        if (code == null || code.isEmpty()) {
            throw new IllegalArgumentException("Spotify authorization code is required.");
        }
        AuthorizationAttempt attempt;
        synchronized (this) {
            attempt = authorizationAttempts.remove(state);
        }
        if (attempt == null || !attempt.expiresAt.isAfter(clock.instant())) {
            throw new IllegalArgumentException("Spotify authorization state is missing, expired, or already used.");
        }

        Map<String, String> form = new LinkedHashMap<>();
        form.put("grant_type", "authorization_code");
        form.put("client_id", config.getClientId());
        form.put("code", code);
        form.put("redirect_uri", config.getRedirectUri().toString());
        form.put("code_verifier", attempt.codeVerifier);
        JsonObject response = executeForm(accountsBaseUri.resolve("/api/token"), form);
        return parseTokens(response, attempt.username, null);
    }

    @Override
    public SpotifyAuthTokens refreshAccessToken(SpotifyAuthTokens storedTokens) {
        if (storedTokens == null || storedTokens.getRefreshToken() == null
                || storedTokens.getRefreshToken().isEmpty()) {
            throw new IllegalArgumentException("A stored Spotify refresh token is required.");
        }

        Map<String, String> form = new LinkedHashMap<>();
        form.put("grant_type", "refresh_token");
        form.put("client_id", config.getClientId());
        form.put("refresh_token", storedTokens.getRefreshToken());
        JsonObject response = executeForm(accountsBaseUri.resolve("/api/token"), form);
        return parseTokens(response, storedTokens.getUsername(), storedTokens);
    }

    @Override
    public MusicProfile fetchUserMusicProfile(String accessToken) {
        if (accessToken == null || accessToken.isEmpty()) {
            throw new IllegalArgumentException("Spotify access token is required.");
        }
        JsonObject currentUser = executeGet(apiBaseUri.resolve("/v1/me"), accessToken);
        String spotifyUserId = requiredString(currentUser, "id", "Spotify did not return a user ID.");

        JsonObject topTracks = executeGet(
                apiBaseUri.resolve("/v1/me/top/tracks?limit=1&time_range=medium_term"), accessToken);
        JsonObject topArtists = executeGet(
                apiBaseUri.resolve("/v1/me/top/artists?limit=1&time_range=medium_term"), accessToken);

        JsonObject track = firstItem(topTracks);
        JsonObject artist = firstItem(topArtists);
        String topTrackName = nullableString(track, "name");
        String topTrackArtist = firstArtistName(track);
        String topArtistName = nullableString(artist, "name");
        String topArtistGenre = firstString(artist == null ? null : artist.getAsJsonArray("genres"));
        return new MusicProfile(spotifyUserId, topTrackName, topArtistName, topTrackArtist, topArtistGenre);
    }

    private JsonObject executeGet(URI uri, String accessToken) {
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(REQUEST_TIMEOUT)
                .header("Authorization", "Bearer " + accessToken)
                .header("Accept", "application/json")
                .GET()
                .build();
        return executeJson(request);
    }

    private JsonObject executeForm(URI uri, Map<String, String> values) {
        StringBuilder body = new StringBuilder();
        for (Map.Entry<String, String> value : values.entrySet()) {
            if (body.length() > 0) {
                body.append('&');
            }
            body.append(encode(value.getKey())).append('=').append(encode(value.getValue()));
        }
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(REQUEST_TIMEOUT)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();
        return executeJson(request);
    }

    private JsonObject executeJson(HttpRequest request) {
        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SpotifyApiException("Spotify request was interrupted.", e);
        } catch (IOException e) {
            throw new SpotifyApiException("Could not reach Spotify.", e);
        }

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new SpotifyApiException(
                    "Spotify returned HTTP " + response.statusCode() + ".",
                    response.statusCode(),
                    errorCode(response.body()));
        }
        try {
            JsonElement parsed = JsonParser.parseString(response.body());
            if (!parsed.isJsonObject()) {
                throw new SpotifyApiException("Spotify returned an unexpected response.", response.statusCode(), null);
            }
            return parsed.getAsJsonObject();
        } catch (JsonParseException e) {
            throw new SpotifyApiException("Spotify returned invalid JSON.", e);
        }
    }

    private SpotifyAuthTokens parseTokens(JsonObject response, String username, SpotifyAuthTokens previous) {
        String accessToken = requiredString(response, "access_token", "Spotify response had no access token.");
        String refreshToken = nullableString(response, "refresh_token");
        if (refreshToken == null && previous != null) {
            refreshToken = previous.getRefreshToken();
        }
        if (refreshToken == null || refreshToken.isEmpty()) {
            throw new SpotifyApiException("Spotify response had no refresh token.", 200, null);
        }

        String scopes = nullableString(response, "scope");
        if (scopes == null && previous != null) {
            scopes = previous.getScopes();
        }
        Instant authorizedAt = previous == null ? clock.instant() : previous.getAuthorizedAt();
        Long expiresIn = response.has("expires_in") && response.get("expires_in").isJsonPrimitive()
                ? response.get("expires_in").getAsLong()
                : null;
        return new SpotifyAuthTokens(username, accessToken, refreshToken, scopes, authorizedAt, expiresIn);
    }

    private static JsonObject firstItem(JsonObject response) {
        JsonArray items = response.getAsJsonArray("items");
        return items == null || items.size() == 0 || !items.get(0).isJsonObject()
                ? null
                : items.get(0).getAsJsonObject();
    }

    private static String firstArtistName(JsonObject track) {
        if (track == null) {
            return null;
        }
        JsonArray artists = track.getAsJsonArray("artists");
        if (artists == null || artists.size() == 0 || !artists.get(0).isJsonObject()) {
            return null;
        }
        return nullableString(artists.get(0).getAsJsonObject(), "name");
    }

    private static String firstString(JsonArray values) {
        return values == null || values.size() == 0 || !values.get(0).isJsonPrimitive()
                ? null
                : values.get(0).getAsString();
    }

    private static String requiredString(JsonObject object, String key, String errorMessage) {
        String value = nullableString(object, key);
        if (value == null || value.isEmpty()) {
            throw new SpotifyApiException(errorMessage, 200, null);
        }
        return value;
    }

    private static String nullableString(JsonObject object, String key) {
        if (object == null || !object.has(key) || object.get(key).isJsonNull()
                || !object.get(key).isJsonPrimitive()) {
            return null;
        }
        return object.get(key).getAsString();
    }

    private static String errorCode(String body) {
        try {
            JsonElement parsed = JsonParser.parseString(body);
            if (parsed.isJsonObject()) {
                return nullableString(parsed.getAsJsonObject(), "error");
            }
        } catch (JsonParseException ignored) {
            return null;
        }
        return null;
    }

    private synchronized void removeExpiredAuthorizationAttempts() {
        Instant now = clock.instant();
        authorizationAttempts.entrySet().removeIf(entry -> !entry.getValue().expiresAt.isAfter(now));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static final class AuthorizationAttempt {
        private final String username;
        private final String codeVerifier;
        private final Instant expiresAt;

        private AuthorizationAttempt(String username, String codeVerifier, Instant expiresAt) {
            this.username = username;
            this.codeVerifier = codeVerifier;
            this.expiresAt = expiresAt;
        }
    }
}
