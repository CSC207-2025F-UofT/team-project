package data_access;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.talk_to_npc.NpcDialogueException;
import use_case.talk_to_npc.NpcDialogueRequest;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Tests the LLM generator without the internet, a key, or any cost.
 *
 * Each test starts a tiny pretend "LLM" web server on this computer and
 * points the generator at it. The pretend server remembers what it was
 * sent and answers with whatever the test tells it to, so we can check
 * both what the generator asks for and how it copes with every kind of
 * answer, good and bad.
 *
 * To try the real thing, run manual.TryTheLlm instead.
 */
class LlmNpcDialogueGeneratorTest {

    private HttpServer server;
    private String baseUrl;

    // What the pretend server will answer with.
    private int statusToSend = 200;
    private String bodyToSend = "";
    private long delayMillis = 0;

    // What the pretend server was sent.
    private String pathReceived;
    private String authorizationReceived;
    private String bodyReceived;

    @BeforeEach
    void startPretendServer() throws IOException {
        // Port 0 means "pick any free port".
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                pathReceived = exchange.getRequestURI().getPath();
                authorizationReceived = exchange.getRequestHeaders().getFirst("Authorization");
                bodyReceived = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

                try {
                    Thread.sleep(delayMillis);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                byte[] bytes = bodyToSend.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(statusToSend, bytes.length);
                OutputStream out = exchange.getResponseBody();
                out.write(bytes);
                out.close();
            }
        });
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stopPretendServer() {
        server.stop(0);
    }

    /** A generator that talks to the pretend server and gives up after 3 seconds. */
    private LlmNpcDialogueGenerator makeGenerator() {
        return new LlmNpcDialogueGenerator("test-key", 3000, baseUrl);
    }

    private NpcDialogueRequest makeRequest() {
        return new NpcDialogueRequest("Shawarma Lady", "Blunt but kind.", "unknown",
                "Day 2 of 7. Energy 40 out of 100.", "Complain about the prices", "She glares at you.");
    }

    /**
     * Builds a normal, successful answer from the API whose text is the
     * given string. This is the shape the real Chat Completions API uses.
     */
    private String messageWithText(String text) {
        return chatCompletion(text, null, "stop");
    }

    /**
     * @param content      the text of the answer, or null for none
     * @param refusal      why the model declined, or null if it did not
     * @param finishReason "stop" normally, "length" if it ran out of room
     */
    private String chatCompletion(String content, String refusal, String finishReason) {
        JSONObject message = new JSONObject();
        message.put("role", "assistant");
        message.put("content", content == null ? JSONObject.NULL : content);
        message.put("refusal", refusal == null ? JSONObject.NULL : refusal);

        JSONObject choice = new JSONObject();
        choice.put("index", 0);
        choice.put("message", message);
        choice.put("finish_reason", finishReason);

        JSONObject usage = new JSONObject();
        usage.put("prompt_tokens", 100);
        usage.put("completion_tokens", 20);
        usage.put("total_tokens", 120);

        JSONObject completion = new JSONObject();
        completion.put("id", "chatcmpl-test");
        completion.put("object", "chat.completion");
        completion.put("model", LlmNpcDialogueGenerator.MODEL);
        completion.put("choices", new JSONArray().put(choice));
        completion.put("usage", usage);
        return completion.toString();
    }

    /** An error answer from the API, in the shape the real API uses. */
    private String errorBody(String type, String message) {
        JSONObject error = new JSONObject();
        error.put("type", type);
        error.put("message", message);
        JSONObject body = new JSONObject();
        body.put("error", error);
        return body.toString();
    }

    /** Checks that generating a reply fails, and returns the reason given. */
    private String assertGenerateFails(LlmNpcDialogueGenerator generator) {
        try {
            generator.generate(makeRequest());
            fail("Expected the generator to fail.");
            return null;
        } catch (NpcDialogueException e) {
            return e.getMessage();
        }
    }

    // ---------- when the LLM answers properly ----------

    @Test
    void returnsTheReplyTheLlmWrote() {
        bodyToSend = messageWithText("{\"reply\": \"Tahini does not grow on trees, kid. Next!\"}");

        String reply = makeGenerator().generate(makeRequest());

        assertEquals("Tahini does not grow on trees, kid. Next!", reply);
    }

    @Test
    void sendsTheRequestToTheChatEndpointWithTheKey() {
        bodyToSend = messageWithText("{\"reply\": \"Next!\"}");

        makeGenerator().generate(makeRequest());

        assertEquals("/v1/chat/completions", pathReceived);
        // OpenAI wants the key as "Bearer <key>" in the Authorization header.
        assertEquals("Bearer test-key", authorizationReceived);
    }

    @Test
    void asksForTheRightModelAndAShortJsonAnswer() {
        bodyToSend = messageWithText("{\"reply\": \"Next!\"}");

        makeGenerator().generate(makeRequest());

        JSONObject sent = new JSONObject(bodyReceived);
        assertEquals("gpt-6-luna", sent.getString("model"));
        // Enough room for the model to think and then write its line (it
        // needed up to about 300 on the real prompts), but not unlimited.
        int limit = sent.getInt("max_completion_tokens");
        assertTrue(limit >= 600, "the limit is " + limit);
        assertTrue(limit <= 2000, "the limit is " + limit);

        JSONObject responseFormat = sent.getJSONObject("response_format");
        assertEquals("json_schema", responseFormat.getString("type"));
        JSONObject jsonSchema = responseFormat.getJSONObject("json_schema");
        assertTrue(jsonSchema.getBoolean("strict"));
        JSONObject schema = jsonSchema.getJSONObject("schema");
        assertEquals("object", schema.getString("type"));
        assertEquals("string", schema.getJSONObject("properties").getJSONObject("reply").getString("type"));
        assertEquals("reply", schema.getJSONArray("required").getString(0));
        assertFalse(schema.getBoolean("additionalProperties"));
    }

    @Test
    void sendsTheCharacterAndThePlayersChoiceAsTheUserMessage() {
        bodyToSend = messageWithText("{\"reply\": \"Next!\"}");

        makeGenerator().generate(makeRequest());

        // The first message is our instructions, the second is this moment.
        JSONArray messages = new JSONObject(bodyReceived).getJSONArray("messages");
        assertEquals(2, messages.length());
        assertEquals("system", messages.getJSONObject(0).getString("role"));
        assertEquals(LlmNpcDialogueGenerator.SYSTEM_PROMPT, messages.getJSONObject(0).getString("content"));
        assertEquals("user", messages.getJSONObject(1).getString("role"));
        String content = messages.getJSONObject(1).getString("content");
        assertTrue(content.contains("Shawarma Lady"));
        assertTrue(content.contains("Complain about the prices"));
        assertTrue(content.contains("She glares at you."));
    }

    // ---------- when something goes wrong ----------

    @Test
    void failsWhenTheKeyIsNotAccepted() {
        statusToSend = 401;
        bodyToSend = errorBody("invalid_request_error", "Incorrect API key provided");

        String reason = assertGenerateFails(makeGenerator());

        // The reason should point whoever is running the game at the fix.
        assertTrue(reason.contains("LLM_API_KEY"));
    }

    @Test
    void failsWhenTheApiSaysThereAreTooManyRequests() {
        statusToSend = 429;
        bodyToSend = errorBody("rate_limit_exceeded", "slow down");

        assertGenerateFails(makeGenerator());
    }

    @Test
    void failsWhenTheApiHasAServerError() {
        statusToSend = 500;
        bodyToSend = errorBody("server_error", "something broke");

        assertGenerateFails(makeGenerator());
    }

    @Test
    void failsWhenTheApiRejectsTheRequest() {
        statusToSend = 400;
        bodyToSend = errorBody("invalid_request_error", "bad request");

        assertGenerateFails(makeGenerator());
    }

    @Test
    void failsWhenTheLlmDeclinesToAnswer() {
        bodyToSend = chatCompletion(null, "I cannot help with that.", "stop");

        assertGenerateFails(makeGenerator());
    }

    @Test
    void failsWhenTheLlmRunsOutOfRoom() {
        bodyToSend = chatCompletion("{\"reply\": \"Next! And anoth", null, "length");

        assertGenerateFails(makeGenerator());
    }

    @Test
    void failsWhenTheAnswerHasNoText() {
        bodyToSend = chatCompletion(null, null, "stop");

        assertGenerateFails(makeGenerator());
    }

    @Test
    void failsWhenTheAnswerIsNotAChatCompletion() {
        bodyToSend = "{\"hello\": \"there\"}";

        assertGenerateFails(makeGenerator());
    }

    @Test
    void failsWhenTheTextIsNotTheJsonWeAskedFor() {
        bodyToSend = messageWithText("Here you go: Next!");

        assertGenerateFails(makeGenerator());
    }

    @Test
    void failsWhenTheReplyIsLongerThanFortyWords() {
        String longReply = "";
        for (int i = 0; i < 41; i++) {
            longReply = longReply + "word ";
        }
        bodyToSend = messageWithText("{\"reply\": \"" + longReply.trim() + "\"}");

        assertGenerateFails(makeGenerator());
    }

    @Test
    void failsQuicklyWhenTheLlmIsTooSlow() {
        bodyToSend = messageWithText("{\"reply\": \"Next!\"}");
        // The server waits 1.5 seconds, but this generator only waits 200 ms.
        delayMillis = 1500;
        LlmNpcDialogueGenerator impatient = new LlmNpcDialogueGenerator("test-key", 200, baseUrl);

        long startedAt = System.currentTimeMillis();
        assertGenerateFails(impatient);
        long waited = System.currentTimeMillis() - startedAt;

        assertTrue(waited < 1200, "waited " + waited + " ms, which is far past the limit");
    }

    @Test
    void failsWhenNothingIsListening() {
        // Stop the server so the address leads nowhere, like having no internet.
        server.stop(0);

        assertGenerateFails(makeGenerator());
    }

    // ---------- the prompt ----------

    @Test
    void userMessageDescribesTheMoment() {
        NpcDialogueRequest request = new NpcDialogueRequest("Stressed TA", "Tired and dry.",
                "Snow, -8 degrees", "Day 3 of 7. Energy 20 out of 100.",
                "Ask for an extension", "The TA laughs. \"No.\"");

        String message = LlmNpcDialogueGenerator.buildUserMessage(request);

        assertTrue(message.contains("Character: Stressed TA"));
        assertTrue(message.contains("About the character: Tired and dry."));
        assertTrue(message.contains("Weather today: Snow, -8 degrees"));
        assertTrue(message.contains("How the player is doing: Day 3 of 7. Energy 20 out of 100."));
        assertTrue(message.contains("The player chose to: Ask for an extension"));
        assertTrue(message.contains("Scripted line (what happens): The TA laughs. \"No.\""));
    }

    @Test
    void userMessageLeavesOutTheWeatherAndPersonaWhenThereAreNone() {
        NpcDialogueRequest request = new NpcDialogueRequest("Stressed TA", "",
                "unknown", "Day 3 of 7.", "Ask for an extension", "The TA laughs.");

        String message = LlmNpcDialogueGenerator.buildUserMessage(request);

        assertFalse(message.contains("Weather"));
        assertFalse(message.contains("About the character"));
        assertTrue(message.contains("Character: Stressed TA"));
    }

    @Test
    void theInstructionsAskForAShortJsonReplyThatKeepsTheFacts() {
        String prompt = LlmNpcDialogueGenerator.SYSTEM_PROMPT;

        assertTrue(prompt.contains("\"reply\""));
        assertTrue(prompt.contains("35 words"));
        assertTrue(prompt.contains("Keep every price"));
    }
}
