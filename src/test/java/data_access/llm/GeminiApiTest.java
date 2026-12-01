package data_access.llm;

import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import entity.ActionType;
import use_case.opponent_action.OpponentUnavailableException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeminiApiTest {
    private static final String BASE_URL = "https://generativelanguage.googleapis.com";
    private static final String MODEL = "gemini-3.5-flash-lite";
    private static final String KEY = "sample-secret-for-tests";
    private final GeminiApi api = new GeminiApi();

    @Test
    void sendsKeyOnlyInGoogleHeaderAndConstrainsTheAnswerToLegalActions() {
        assertEquals(BASE_URL + "/v1beta/models/" + MODEL + ":generateContent", api.endpoint(BASE_URL, MODEL));
        assertEquals(api.endpoint(BASE_URL, MODEL), api.endpoint(BASE_URL, "models/" + MODEL));
        assertEquals(Map.of("x-goog-api-key", KEY, "content-type", "application/json"), api.headers(KEY));
        List<ActionType> legal = List.of(ActionType.RAISE, ActionType.CALL, ActionType.CALL);
        String body = api.requestBody(MODEL, "System instruction", "The pot is 42", legal);
        assertFalse(body.contains(KEY));
        JSONObject request = new JSONObject(body);
        JSONObject system = request.getJSONObject("systemInstruction");
        assertEquals("System instruction", system.getJSONArray("parts").getJSONObject(0).getString("text"));
        JSONObject user = request.getJSONArray("contents").getJSONObject(0);
        assertEquals("user", user.getString("role"));
        assertEquals("The pot is 42", user.getJSONArray("parts").getJSONObject(0).getString("text"));
        JSONObject format = request.getJSONObject("generationConfig").getJSONObject("responseFormat");
        JSONObject text = format.getJSONObject("text");
        assertEquals("APPLICATION_JSON", text.getString("mimeType"));
        JSONObject schema = text.getJSONObject("schema");
        assertEquals(List.of("CALL", "RAISE"),
                schema.getJSONObject("properties").getJSONObject("action").getJSONArray("enum").toList());
        JSONObject claude = new JSONObject(new AnthropicApi().requestBody("model", "system", "user", legal));
        JSONObject claudeFormat = claude.getJSONObject("output_config").getJSONObject("format");
        assertTrue(schema.similar(claudeFormat.getJSONObject("schema")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "..", "../models/other", "models/models/other",
            "model?key=oops", "//example.org/model"})
    void rejectsAnythingOtherThanAModelId(String invalidModel) {
        assertThrows(IllegalArgumentException.class, () -> api.endpoint(BASE_URL, invalidModel));
    }

    @Test
    void readsOnlyTheCompletedAnswerAndJoinsItsTextParts() throws OpponentUnavailableException {
        List<Map<String, ?>> parts = List.of(Map.of("thought", true, "text", "another action"),
                Map.of("text", "{\"action\":"), Map.of("text", "\"CALL\",\"amount\":0,\"reason\":\"odds\"}"));
        assertEquals("{\"action\":\"CALL\",\"amount\":0,\"reason\":\"odds\"}", api.answerText(reply("STOP", parts)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"MAX_TOKENS", "SAFETY", "RECITATION", "", "UNKNOWN"})
    void rejectsTruncatedOrBlockedDecisionsEvenWithText(String finishReason) {
        assertThrows(OpponentUnavailableException.class,
                () -> api.answerText(reply(finishReason, List.of(Map.of("text", "{}")))));
    }

    @Test
    void handlesProviderErrorsAndMalformedOrMissingAnswersWithoutEchoingInput() {
        for (LlmHttpReply reply : List.of(new LlmHttpReply(403, KEY), new LlmHttpReply(200, KEY),
                new LlmHttpReply(200, "{\"promptFeedback\":{\"blockReason\":\"SAFETY\"}}"),
                reply("STOP", List.of(Map.of("thought", true, "text", KEY))))) {
            OpponentUnavailableException failure = assertThrows(OpponentUnavailableException.class,
                    () -> api.answerText(reply));
            assertFalse(failure.getMessage().contains(KEY));
            assertNull(failure.getCause());
        }
    }

    private static LlmHttpReply reply(String finishReason, List<Map<String, ?>> parts) {
        JSONObject candidate = new JSONObject()
                .put("finishReason", finishReason)
                .put("content", Map.of("parts", parts));
        return new LlmHttpReply(200, new JSONObject().put("candidates", List.of(candidate)).toString());
    }
}
