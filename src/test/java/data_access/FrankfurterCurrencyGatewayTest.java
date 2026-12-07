package data_access;

import org.json.JSONException;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class FrankfurterCurrencyGatewayTest {
    @Test
    void requestsCurrencyPairAndParsesRate() throws IOException {
        try (FixtureHttpServer server = new FixtureHttpServer()) {
            server.respond("/rate/CAD/JPY", 200, "{\"rate\":105.75}");
            FrankfurterCurrencyGateway gateway = new FrankfurterCurrencyGateway(server.url("/rate"));

            assertEquals(105.75, gateway.getExchangeRate("CAD", "JPY"));
            assertEquals("/rate/CAD/JPY", server.nextRequest().getPath());
        }
    }

    @Test
    void rejectsMissingRate() throws IOException {
        try (FixtureHttpServer server = new FixtureHttpServer()) {
            server.respond("/rate/CAD/JPY", 200, "{}");
            FrankfurterCurrencyGateway gateway = new FrankfurterCurrencyGateway(server.url("/rate"));

            assertThrows(JSONException.class, () -> gateway.getExchangeRate("CAD", "JPY"));
        }
    }

    @Test
    void reportsServiceError() throws IOException {
        try (FixtureHttpServer server = new FixtureHttpServer()) {
            server.respond("/rate/CAD/JPY", 503, "Service unavailable");
            FrankfurterCurrencyGateway gateway = new FrankfurterCurrencyGateway(server.url("/rate"));

            RuntimeException error = assertThrows(RuntimeException.class,
                    () -> gateway.getExchangeRate("CAD", "JPY"));
            assertTrue(error.getMessage().contains("503"));
        }
    }
}
