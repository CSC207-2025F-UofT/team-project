package SpotifyApi;

import UseCases.Core.MusicProfile;
import UseCases.SpotifyAuthorization.SpotifyAuthTokens;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class SpotifyDataAccessObjectTest {
    @Test
    public void usesPkceExchangesAndRefreshesTokensAndFetchesMusicProfile() throws Exception {
        AtomicReference<String> tokenRequestBody = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/token", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            tokenRequestBody.set(body);
            if (body.contains("grant_type=authorization_code")) {
                respond(exchange, 200,
                        "{\"access_token\":\"access-1\",\"refresh_token\":\"refresh-1\","
                                + "\"scope\":\"user-read-private user-top-read\",\"expires_in\":3600}");
            } else {
                respond(exchange, 200, "{\"access_token\":\"access-2\",\"expires_in\":3600}");
            }
        });
        server.createContext("/v1/me", exchange -> respond(exchange, 200, "{\"id\":\"spotify-user\"}"));
        server.createContext("/v1/me/top/tracks", exchange -> respond(
                exchange, 200, "{\"items\":[{\"name\":\"Top Song\",\"artists\":[{\"name\":\"Top Artist\"}]}]}"));
        server.createContext("/v1/me/top/artists", exchange -> respond(
                exchange, 200, "{\"items\":[{\"name\":\"Top Artist\",\"genres\":[\"indie\"]}]}"));
        server.start();

        try {
            URI baseUri = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
            SpotifyDataAccessObject gateway = new SpotifyDataAccessObject(
                    new SpotifyConfig("client-id", URI.create("http://127.0.0.1:8888/callback")),
                    HttpClient.newHttpClient(),
                    baseUri,
                    baseUri,
                    Clock.fixed(Instant.parse("2025-01-01T00:00:00Z"), ZoneOffset.UTC));

            String authorizationUrl = gateway.buildAuthorizationUrl("app-user", "state-value");
            assertTrue(authorizationUrl.contains("code_challenge_method=S256"));
            assertTrue(authorizationUrl.contains("state=state-value"));
            String codeChallenge = queryParameter(authorizationUrl, "code_challenge");

            SpotifyAuthTokens tokens = gateway.exchangeCodeForAccessTokens("auth-code", "state-value");

            assertEquals("app-user", tokens.getUsername());
            assertEquals("refresh-1", tokens.getRefreshToken());
            String verifier = formParameter(tokenRequestBody.get(), "code_verifier");
            assertTrue(verifier.length() >= 43);
            byte[] challengeDigest = MessageDigest.getInstance("SHA-256")
                    .digest(verifier.getBytes(StandardCharsets.US_ASCII));
            assertEquals(codeChallenge, Base64.getUrlEncoder().withoutPadding().encodeToString(challengeDigest));

            SpotifyAuthTokens refreshedTokens = gateway.refreshAccessToken(tokens);
            assertEquals("refresh-1", refreshedTokens.getRefreshToken());
            assertEquals("access-2", refreshedTokens.getAccessToken());

            MusicProfile profile = gateway.fetchUserMusicProfile(refreshedTokens.getAccessToken());
            assertEquals("spotify-user", profile.getUserId());
            assertEquals("Top Song", profile.getTopTrack());
            assertEquals("Top Artist", profile.getTopTrackArtist());
            assertEquals("Top Artist", profile.getTopArtist());
            assertEquals("indie", profile.getTopGenre());

            try {
                gateway.exchangeCodeForAccessTokens("another-code", "state-value");
                throw new AssertionError("Expected the authorization state to be one-time use.");
            } catch (IllegalArgumentException expected) {
                assertNotNull(expected.getMessage());
            }
        } finally {
            server.stop(0);
        }
    }

    private static void respond(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }

    private static String queryParameter(String url, String key) {
        return formParameter(URI.create(url).getRawQuery(), key);
    }

    private static String formParameter(String form, String key) {
        Map<String, String> values = new HashMap<>();
        for (String part : form.split("&")) {
            String[] pair = part.split("=", 2);
            values.put(
                    URLDecoder.decode(pair[0], StandardCharsets.UTF_8),
                    pair.length == 1 ? "" : URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
        }
        return values.get(key);
    }
}
