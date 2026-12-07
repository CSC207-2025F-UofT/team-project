package data_access;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.talk_to_npc.NpcDialogueException;
import use_case.talk_to_npc.NpcDialogueGeneratorInterface;
import use_case.talk_to_npc.NpcDialogueRequest;
import use_case.talk_to_npc.TalkToNpcInteractor;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Asks an LLM (one of OpenAI's GPT models, through the OpenAI API) to
 * write a character's reply in that character's own voice.
 *
 * This is the only class in the game that talks to the LLM. It sends the
 * character's persona, how the player is doing, what the player said and
 * the scripted line, and asks for one short line back as JSON.
 *
 * It uses Java's built-in HttpClient and org.json, the same way the
 * weather class does, so the game needs no extra library for it.
 *
 * It is allowed to fail. If anything goes wrong (no internet, a bad key,
 * a slow or strange answer) it throws an NpcDialogueException, and the
 * FallbackNpcDialogueGenerator that wraps it shows the scripted line.
 * The game never depends on this class working.
 */
public class LlmNpcDialogueGenerator implements NpcDialogueGeneratorInterface {

    /** Where the real OpenAI API lives. */
    public static final String BASE_URL = "https://api.openai.com";

    /**
     * GPT-6 Luna is the smallest and cheapest model in OpenAI's current
     * GPT-6 family. The replies are one short line each and the player is
     * waiting, so a small, fast model is the right size for the job. When
     * we tried it on the real prompt it answered in about a second and
     * kept to the scripted facts.
     */
    public static final String MODEL = "gpt-6-luna";

    /**
     * Room for the answer. The reply itself is at most 40 words, but the
     * model also thinks before it writes, and that thinking is counted
     * against the same limit. With 200 it sometimes spent the whole lot
     * on thinking and sent back no reply at all, so the scripted line was
     * used instead. On the real prompts it used up to about 300, so 1000
     * leaves plenty of room. NpcReplyParser still refuses a reply that
     * is too long, and the time limit still stops a slow one.
     */
    static final int MAX_TOKENS = 1000;

    /** The instructions that are the same for every character and every reply. */
    static final String SYSTEM_PROMPT =
            "You write single lines of dialogue for characters in UofTears, a comedy survival game "
            + "about a University of Toronto student trying to get through one rough week.\n\n"
            + "Each request describes a character, how the player is doing, what the player just "
            + "said, and a scripted line that says what happens at this moment. Rewrite the scripted "
            + "line the way this character would really say it, reacting to the player's situation "
            + "where it fits.\n\n"
            + "The game has already decided what happens, so the facts in the scripted line are "
            + "fixed. Keep every price, every item that changes hands, and whether the character "
            + "helps or refuses exactly as scripted. Do not add any new offer, reward, price or "
            + "promise.\n\n"
            + "Write what the character says, with at most one short action. Use 35 words or fewer. "
            + "Keep the humour light and suitable for a classroom demo.\n\n"
            + "Answer with a JSON object that has one field, \"reply\", holding the line.";

    private final HttpClient client;
    private final String apiKey;
    private final Duration timeout;
    private final String baseUrl;

    /**
     * @param apiKey        the OpenAI API key (see LlmApiKey)
     * @param timeoutMillis how long one request may take before it is abandoned
     */
    public LlmNpcDialogueGenerator(String apiKey, long timeoutMillis) {
        this(apiKey, timeoutMillis, BASE_URL);
    }

    /**
     * @param baseUrl where to send the requests. The game uses the real
     *                OpenAI API. The tests pass the address of a small
     *                pretend server so they never use the internet.
     */
    LlmNpcDialogueGenerator(String apiKey, long timeoutMillis, String baseUrl) {
        this.apiKey = apiKey;
        this.timeout = Duration.ofMillis(timeoutMillis);
        this.baseUrl = baseUrl;
        this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override
    public String generate(NpcDialogueRequest request) {
        // The key goes in the Authorization header, which is how OpenAI
        // wants it. There are no retries: a retry would double the wait,
        // and the scripted line is a better use of the player's time.
        HttpRequest httpRequest = HttpRequest.newBuilder(URI.create(baseUrl + "/v1/chat/completions"))
                .timeout(timeout)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(buildRequestBody(request).toString()))
                .build();

        HttpResponse<String> response;
        try {
            response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new NpcDialogueException("the LLM could not be reached, or it took too long", e);
        } catch (InterruptedException e) {
            // Someone asked this thread to stop, so remember that and give up.
            Thread.currentThread().interrupt();
            throw new NpcDialogueException("the request to the LLM was interrupted", e);
        }

        int status = response.statusCode();
        if (status == 401) {
            throw new NpcDialogueException("the API key was not accepted (check "
                    + LlmApiKey.VARIABLE_NAME + ")");
        }
        if (status == 429) {
            throw new NpcDialogueException("the LLM is getting too many requests right now");
        }
        if (status != 200) {
            throw new NpcDialogueException("the LLM API answered with an error (status " + status + ")");
        }

        return NpcReplyParser.parse(readText(response.body()));
    }

    /**
     * Builds the JSON we send. It has the model, the two messages (our
     * instructions, then this moment in the game), a limit on the length
     * of the answer, and the shape the answer has to have.
     */
    static JSONObject buildRequestBody(NpcDialogueRequest request) {
        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", "system");
        systemMessage.put("content", SYSTEM_PROMPT);

        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content", buildUserMessage(request));

        JSONArray messages = new JSONArray();
        messages.put(systemMessage);
        messages.put(userMessage);

        JSONObject body = new JSONObject();
        body.put("model", MODEL);
        body.put("messages", messages);
        body.put("max_completion_tokens", MAX_TOKENS);
        body.put("response_format", makeResponseFormat());
        return body;
    }

    /**
     * Pulls the text of the answer out of what the API sent back. The
     * answer is in choices[0].message.content.
     */
    private String readText(String responseBody) {
        JSONObject choice;
        JSONObject message;
        try {
            JSONObject root = new JSONObject(responseBody);
            choice = root.getJSONArray("choices").getJSONObject(0);
            message = choice.getJSONObject("message");
        } catch (JSONException e) {
            throw new NpcDialogueException("the LLM API sent back something we could not read", e);
        }

        // The model can decline to answer, or run out of room before it
        // finishes. Either way there is no complete reply to use.
        if (!message.optString("refusal", "").isEmpty()) {
            throw new NpcDialogueException("the LLM declined to write this line");
        }
        if ("length".equals(choice.optString("finish_reason", ""))) {
            throw new NpcDialogueException("the LLM ran out of room before finishing its answer");
        }

        // optString gives "" when the content is missing or null.
        String text = message.optString("content", "");
        if (text.isEmpty()) {
            throw new NpcDialogueException("the LLM's answer had no text in it");
        }
        return text;
    }

    /**
     * Writes the part of the prompt that changes every time: who is
     * speaking, how the player is doing, and what was just said.
     */
    static String buildUserMessage(NpcDialogueRequest request) {
        String message = "Character: " + request.getNpcName() + "\n";
        if (!request.getPersona().isEmpty()) {
            message = message + "About the character: " + request.getPersona() + "\n";
        }
        // Until the game has real weather (Story 9) there is nothing to
        // say about it, and "unknown" would only confuse the model.
        if (!TalkToNpcInteractor.WEATHER_UNKNOWN.equals(request.getWeather())) {
            message = message + "Weather today: " + request.getWeather() + "\n";
        }
        message = message + "How the player is doing: " + request.getPlayerSummary() + "\n";
        message = message + "The player chose to: " + request.getPlayerChoice() + "\n";
        message = message + "Scripted line (what happens): " + request.getScriptedLine() + "\n";
        return message;
    }

    /**
     * Describes the JSON we want back: an object with exactly one field,
     * "reply", which is a string. In JSON Schema that is
     *
     *   { "type": "object",
     *     "properties": { "reply": { "type": "string" } },
     *     "required": ["reply"],
     *     "additionalProperties": false }
     *
     * "strict" makes the API promise the answer follows this shape, with
     * nothing before or after it.
     */
    private static JSONObject makeResponseFormat() {
        JSONObject replyField = new JSONObject();
        replyField.put("type", "string");

        JSONObject properties = new JSONObject();
        properties.put("reply", replyField);

        JSONObject schema = new JSONObject();
        schema.put("type", "object");
        schema.put("properties", properties);
        schema.put("required", new JSONArray().put("reply"));
        schema.put("additionalProperties", false);

        JSONObject jsonSchema = new JSONObject();
        jsonSchema.put("name", "npc_reply");
        jsonSchema.put("strict", true);
        jsonSchema.put("schema", schema);

        JSONObject responseFormat = new JSONObject();
        responseFormat.put("type", "json_schema");
        responseFormat.put("json_schema", jsonSchema);
        return responseFormat;
    }
}
