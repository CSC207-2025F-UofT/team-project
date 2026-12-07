package data_access.external;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.food_bank.import_food.ExternalFoodSearchResult;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration-style tests for the USDA FoodData Central
 * data access implementation.
 *
 * <p>Uses an embedded local HTTP server to simulate USDA
 * API responses without requiring an internet connection
 * or a real API key.</p>
 *
 * <p>Tests HTTP request construction, JSON parsing,
 * nutrient mapping, incomplete food records, empty results,
 * and error handling.</p>
 */
class USDAFoodDataAccessObjectTest {

    /** Test API key used only for the local HTTP server. */
    private static final String TEST_API_KEY = "test-api-key";

    /** USDA-style API path exposed by the local server. */
    private static final String SEARCH_PATH =
            "/fdc/v1/foods/search";

    /** Local server simulating USDA FoodData Central. */
    private HttpServer server;

    /** Data access implementation under test. */
    private USDAFoodDataAccessObject dataAccess;

    /** Status code returned by the local server. */
    private volatile int responseStatus;

    /** JSON body returned by the local server. */
    private volatile String responseBody;

    /** Last HTTP method received by the local server. */
    private final AtomicReference<String> lastMethod =
            new AtomicReference<>();

    /** Last request body received by the local server. */
    private final AtomicReference<String> lastRequestBody =
            new AtomicReference<>();

    /** Last request URL received by the local server. */
    private final AtomicReference<URI> lastRequestUri =
            new AtomicReference<>();

    /**
     * Starts a fresh local HTTP server before each test.
     *
     * @throws IOException if the server cannot be created
     */
    @BeforeEach
    void setUp() throws IOException {
        responseStatus = 200;
        responseBody = "{\"foods\":[]}";

        lastMethod.set(null);
        lastRequestBody.set(null);
        lastRequestUri.set(null);

        server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0),
                0);

        server.createContext(SEARCH_PATH, this::handleRequest);
        server.start();

        URI endpoint = URI.create(
                "http://127.0.0.1:"
                        + server.getAddress().getPort()
                        + SEARCH_PATH);

        dataAccess = new USDAFoodDataAccessObject(
                TEST_API_KEY,
                endpoint);
    }

    /**
     * Stops the local HTTP server after each test.
     */
    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    /**
     * Verifies that a valid USDA response is converted
     * into an external food search result.
     *
     * @throws Exception if the search request fails
     */
    @Test
    void testSuccessfulSearch() throws Exception {
        responseBody = foodsResponse(
                foodJson(
                        1001,
                        "Bananas, raw",
                        nutrientJson(1008, 89.0, "KCAL"),
                        nutrientJson(1003, 1.1, "G"),
                        nutrientJson(1005, 22.8, "G"),
                        nutrientJson(1004, 0.3, "G")));

        List<ExternalFoodSearchResult> results =
                dataAccess.searchFoods("banana");

        assertEquals(1, results.size());

        ExternalFoodSearchResult banana = results.get(0);

        assertEquals("1001", banana.getExternalId());
        assertEquals("Bananas, raw", banana.getName());
        assertEquals(89.0, banana.getCalories(), 0.0001);
        assertEquals(1.1, banana.getProtein(), 0.0001);
        assertEquals(22.8, banana.getCarbs(), 0.0001);
        assertEquals(0.3, banana.getFat(), 0.0001);
    }

    @Test
    void retainsPartialNutritionForRecipesWithoutOfferingIncompleteImports() throws Exception {
        responseBody = foodsResponse(foodJson(1001, "Eggplant, raw",
                nutrientJson(1008, 25.0, "KCAL"),
                nutrientJson(1003, 1.0, "G")));

        var results = dataAccess.searchNutrition("eggplant");

        assertEquals(1, results.size());
        assertEquals(25.0, results.get(0).calories);
        assertEquals(1.0, results.get(0).macros.protein);
        assertNull(results.get(0).macros.carbs);
        assertNull(results.get(0).macros.fat);
        assertTrue(dataAccess.searchFoods("eggplant").isEmpty());
    }

    /**
     * Verifies that the adapter constructs an HTTP POST
     * request with the correct search query and data types.
     *
     * @throws Exception if the search request fails
     */
    @Test
    void testRequestConstruction() throws Exception {
        dataAccess.searchFoods("  chicken breast  ");

        assertEquals("POST", lastMethod.get());

        assertNotNull(lastRequestUri.get());
        assertEquals(
                SEARCH_PATH,
                lastRequestUri.get().getPath());

        assertTrue(
                lastRequestUri.get().getRawQuery()
                        .contains("api_key=" + TEST_API_KEY));

        assertNotNull(lastRequestBody.get());

        com.google.gson.JsonObject body =
                com.google.gson.JsonParser.parseString(
                        lastRequestBody.get()).getAsJsonObject();

        assertEquals(
                "chicken breast",
                body.get("query").getAsString());

        assertEquals(
                25,
                body.get("pageSize").getAsInt());

        assertEquals(
                1,
                body.get("pageNumber").getAsInt());

        assertEquals(
                3,
                body.getAsJsonArray("dataType").size());
    }

    /**
     * Verifies that an API response with no matches
     * produces an empty result list.
     *
     * @throws Exception if the search request fails
     */
    @Test
    void testEmptySearchResults() throws Exception {
        responseBody = "{\"foods\":[]}";

        List<ExternalFoodSearchResult> results =
                dataAccess.searchFoods("unknown food");

        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    /**
     * Verifies that foods missing required nutritional
     * values are skipped rather than assigning zero.
     *
     * @throws Exception if the search request fails
     */
    @Test
    void testMissingNutrientsAreSkipped() throws Exception {
        String incompleteFood = foodJson(
                1001,
                "Incomplete food",
                nutrientJson(1008, 100.0, "KCAL"),
                nutrientJson(1003, 5.0, "G"),
                nutrientJson(1005, 20.0, "G"));

        String completeFood = foodJson(
                1002,
                "Complete food",
                nutrientJson(1008, 120.0, "KCAL"),
                nutrientJson(1003, 8.0, "G"),
                nutrientJson(1005, 15.0, "G"),
                nutrientJson(1004, 3.0, "G"));

        responseBody = foodsResponse(
                incompleteFood,
                completeFood);

        List<ExternalFoodSearchResult> results =
                dataAccess.searchFoods("food");

        assertEquals(1, results.size());
        assertEquals(
                "Complete food",
                results.get(0).getName());
    }

    /**
     * Verifies that genuine zero-valued nutrients
     * are preserved.
     *
     * @throws Exception if the search request fails
     */
    @Test
    void testZeroNutrientValuesAreValid() throws Exception {
        responseBody = foodsResponse(
                foodJson(
                        1003,
                        "Zero carbohydrate food",
                        nutrientJson(1008, 50.0, "KCAL"),
                        nutrientJson(1003, 10.0, "G"),
                        nutrientJson(1005, 0.0, "G"),
                        nutrientJson(1004, 1.0, "G")));

        List<ExternalFoodSearchResult> results =
                dataAccess.searchFoods("zero");

        assertEquals(1, results.size());
        assertEquals(
                0.0,
                results.get(0).getCarbs(),
                0.0001);
    }

    /**
     * Verifies support for the newer USDA energy
     * identifier 2047.
     *
     * @throws Exception if the search request fails
     */
    @Test
    void testAlternativeEnergyIdentifier() throws Exception {
        responseBody = foodsResponse(
                foodJson(
                        2001,
                        "Alternative energy food",
                        nutrientJson(2047, 145.0, "KCAL"),
                        nutrientJson(1003, 12.0, "G"),
                        nutrientJson(1005, 9.0, "G"),
                        nutrientJson(1004, 7.0, "G")));

        List<ExternalFoodSearchResult> results =
                dataAccess.searchFoods("energy");

        assertEquals(1, results.size());
        assertEquals(
                145.0,
                results.get(0).getCalories(),
                0.0001);
    }

    /**
     * Verifies that unsupported or incorrect nutrient
     * units do not produce misleading results.
     *
     * @throws Exception if the search request fails
     */
    @Test
    void testIncorrectNutrientUnitIsRejected() throws Exception {
        responseBody = foodsResponse(
                foodJson(
                        3001,
                        "Incorrect unit food",
                        nutrientJson(1008, 100.0, "KCAL"),
                        nutrientJson(1003, 5.0, "MG"),
                        nutrientJson(1005, 15.0, "G"),
                        nutrientJson(1004, 2.0, "G")));

        List<ExternalFoodSearchResult> results =
                dataAccess.searchFoods("food");

        assertTrue(results.isEmpty());
    }

    /**
     * Verifies that foods containing negative nutrient
     * amounts are excluded.
     *
     * @throws Exception if the search request fails
     */
    @Test
    void testNegativeNutrientValueIsRejected() throws Exception {
        responseBody = foodsResponse(
                foodJson(
                        3002,
                        "Invalid food",
                        nutrientJson(1008, 100.0, "KCAL"),
                        nutrientJson(1003, -2.0, "G"),
                        nutrientJson(1005, 15.0, "G"),
                        nutrientJson(1004, 2.0, "G")));

        List<ExternalFoodSearchResult> results =
                dataAccess.searchFoods("invalid");

        assertTrue(results.isEmpty());
    }

    /**
     * Verifies that malformed JSON is treated as an
     * I/O failure rather than an empty search result.
     */
    @Test
    void testMalformedJson() {
        responseBody = "{invalid-json";

        assertThrows(
                IOException.class,
                () -> dataAccess.searchFoods("banana"));
    }

    /**
     * Verifies that a response missing the required
     * foods array is treated as invalid.
     */
    @Test
    void testMissingFoodsArray() {
        responseBody = "{\"totalHits\":0}";

        assertThrows(
                IOException.class,
                () -> dataAccess.searchFoods("banana"));
    }

    /**
     * Verifies that API authentication failures
     * are reported through IOException.
     */
    @Test
    void testAuthenticationFailure() {
        responseStatus = 401;
        responseBody = "{\"error\":\"Unauthorized\"}";

        IOException exception = assertThrows(
                IOException.class,
                () -> dataAccess.searchFoods("banana"));

        assertTrue(
                exception.getMessage().contains("authentication"));
    }

    /**
     * Verifies that HTTP 403 is also handled
     * as an authentication failure.
     */
    @Test
    void testForbiddenResponse() {
        responseStatus = 403;

        assertThrows(
                IOException.class,
                () -> dataAccess.searchFoods("banana"));
    }

    /**
     * Verifies that API rate limiting is reported
     * as an I/O failure.
     */
    @Test
    void testRateLimitExceeded() {
        responseStatus = 429;

        IOException exception = assertThrows(
                IOException.class,
                () -> dataAccess.searchFoods("banana"));

        assertTrue(
                exception.getMessage().contains("rate limit"));
    }

    /**
     * Verifies that unexpected server failures
     * are reported as IOException.
     */
    @Test
    void testServerError() {
        responseStatus = 500;
        responseBody = "{\"error\":\"Server error\"}";

        IOException exception = assertThrows(
                IOException.class,
                () -> dataAccess.searchFoods("banana"));

        assertTrue(
                exception.getMessage().contains("500"));
    }

    /**
     * Verifies that empty search queries are rejected
     * before sending an HTTP request.
     */
    @Test
    void testInvalidSearchQueries() {
        assertThrows(
                IllegalArgumentException.class,
                () -> dataAccess.searchFoods(null));

        assertThrows(
                IllegalArgumentException.class,
                () -> dataAccess.searchFoods(""));

        assertThrows(
                IllegalArgumentException.class,
                () -> dataAccess.searchFoods("   "));

        assertNull(lastRequestUri.get());
    }

    /**
     * Verifies that a missing API key is rejected
     * during construction.
     */
    @Test
    void testInvalidApiKey() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new USDAFoodDataAccessObject(null));

        assertThrows(
                IllegalArgumentException.class,
                () -> new USDAFoodDataAccessObject(""));

        assertThrows(
                IllegalArgumentException.class,
                () -> new USDAFoodDataAccessObject("   "));
    }

    /**
     * Handles HTTP requests sent to the local test server.
     *
     * <p>Records incoming request information and sends
     * the currently configured status code and JSON body.</p>
     *
     * @param exchange incoming HTTP request
     * @throws IOException if reading or writing fails
     */
    private void handleRequest(
            HttpExchange exchange) throws IOException {

        try {
            lastMethod.set(
                    exchange.getRequestMethod());

            lastRequestUri.set(
                    exchange.getRequestURI());

            byte[] requestBytes =
                    exchange.getRequestBody().readAllBytes();

            lastRequestBody.set(
                    new String(
                            requestBytes,
                            StandardCharsets.UTF_8));

            byte[] responseBytes =
                    responseBody.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "application/json");

            exchange.sendResponseHeaders(
                    responseStatus,
                    responseBytes.length);

            exchange.getResponseBody().write(responseBytes);
        }
        finally {
            exchange.close();
        }
    }

    /**
     * Builds a USDA-style response containing food records.
     *
     * @param foods zero or more food JSON objects
     * @return complete search response JSON
     */
    private String foodsResponse(String... foods) {
        return "{\"foods\":[" + String.join(",", foods) + "]}";
    }

    /**
     * Builds a USDA-style food record.
     *
     * @param fdcId external food identifier
     * @param description food display name
     * @param nutrients USDA-style nutrient JSON objects
     * @return food record JSON
     */
    private String foodJson(
            int fdcId,
            String description,
            String... nutrients) {

        return "{"
                + "\"fdcId\":" + fdcId + ","
                + "\"description\":\"" + description + "\","
                + "\"foodNutrients\":["
                + String.join(",", nutrients)
                + "]"
                + "}";
    }

    /**
     * Builds a USDA-style nutrient record.
     *
     * @param nutrientId USDA nutrient identifier
     * @param value nutrient amount
     * @param unitName measurement unit
     * @return nutrient record JSON
     */
    private String nutrientJson(
            int nutrientId,
            double value,
            String unitName) {

        return "{"
                + "\"nutrientId\":" + nutrientId + ","
                + "\"value\":" + value + ","
                + "\"unitName\":\"" + unitName + "\""
                + "}";
    }
}