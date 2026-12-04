package data_access;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Converts LocalDateTime objects to and from JSON strings.
 */
public class LocalDateTimeAdapter
        extends TypeAdapter<LocalDateTime> {

    @Override
    public void write(JsonWriter out, LocalDateTime value)
            throws IOException {
        out.value(value.toString());
    }

    @Override
    public LocalDateTime read(JsonReader in)
            throws IOException {
        return LocalDateTime.parse(in.nextString());
    }
}