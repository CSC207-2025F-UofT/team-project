package networking.protocol;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonDeserializer;
import java.time.LocalDateTime;

public class MessageCodec {
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>)
                    (time, type, context) -> new JsonPrimitive(time.toString()))
            .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>)
                    (json, type, context) -> LocalDateTime.parse(json.getAsString()))
            .create();

    public String encode(MessageType type, Object data) {
        Message message = new Message(
                type,
                GSON.toJsonTree(data)
        );

        return GSON.toJson(message);
    }

    public Message decode(String raw) {
        return GSON.fromJson(raw, Message.class);
    }

    public <T> T decodePayload(Message message, Class<T> type) {
        return GSON.fromJson(message.payload(), type);
    }
}