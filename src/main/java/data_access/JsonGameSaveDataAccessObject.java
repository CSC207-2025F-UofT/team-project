package data_access;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.type.LogicalType;
import com.fasterxml.jackson.databind.util.StdConverter;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;
import entity.state.GameSnapshot;
import entity.state.ObjectState;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import use_case.DataAccessException;
import use_case.GameSaveDataAccessInterface;

/** Reads and atomically replaces one schema-4 JSON save file. */
public class JsonGameSaveDataAccessObject implements GameSaveDataAccessInterface {
    private static final ObjectMapper JSON = JsonMapper.builder()
            .addModule(new ParameterNamesModule(JsonCreator.Mode.PROPERTIES))
            .addModule(new Jdk8Module())
            .visibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY)
            .serializationInclusion(JsonInclude.Include.NON_ABSENT)
            .addMixIn(ObjectState.class, ObjectStateJson.class)
            .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS,
                    DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
            .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
            .withCoercionConfig(LogicalType.Textual, config -> config
                    .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail))
            .build();

    // ObjectState calls its identifier "id"; the schema-4 file calls it "objectId".
    private abstract static class ObjectStateJson {
        @JsonProperty("objectId") private String id;
        @JsonDeserialize(converter = CompletedActions.class) private Set<String> completedActionIds;
    }

    // Validate the on-disk list before a Set can silently discard repeated action IDs.
    private static final class CompletedActions extends StdConverter<List<String>, Set<String>> {
        @Override
        public Set<String> convert(List<String> actions) {
            Set<String> distinct = new LinkedHashSet<>(actions);
            if (distinct.size() != actions.size()) {
                throw new IllegalArgumentException("Repeated completed action ID");
            }
            return distinct;
        }
    }

    private final Path saveFile;

    public JsonGameSaveDataAccessObject() {
        this(Path.of("data", "savegame.json"));
    }

    public JsonGameSaveDataAccessObject(Path saveFile) {
        this.saveFile = Objects.requireNonNull(saveFile, "saveFile").toAbsolutePath();
        if (this.saveFile.getFileName() == null) {
            throw new IllegalArgumentException("The save slot must be a file path");
        }
    }

    @Override
    public void save(GameSnapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot");
        Path temporary = null;
        try {
            Path directory = Files.createDirectories(saveFile.getParent());
            temporary = Files.createTempFile(directory, ".save-", ".tmp");
            writeSnapshot(temporary, snapshot);
            replaceSave(temporary);
        } catch (IOException | RuntimeException failure) {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException | RuntimeException cleanupFailure) {
                    failure.addSuppressed(cleanupFailure);
                }
            }
            String message = failure instanceof AtomicMoveNotSupportedException
                    ? "The file system does not support atomic save replacement."
                    : "Could not write the game save.";
            throw new DataAccessException(message, failure);
        }
    }

    void writeSnapshot(Path temporary, GameSnapshot snapshot) throws IOException {
        try (OutputStream output = Files.newOutputStream(temporary)) {
            JSON.writeValue(output, snapshot);
        }
    }

    void replaceSave(Path temporary) throws IOException {
        Files.move(temporary, saveFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    @Override
    public Optional<GameSnapshot> load() {
        try (InputStream input = Files.newInputStream(saveFile)) {
            GameSnapshot snapshot = JSON.readValue(input, GameSnapshot.class);
            if (snapshot == null) {
                throw new DataAccessException("The save file contains no game snapshot.");
            }
            return Optional.of(snapshot);
        } catch (NoSuchFileException missing) {
            return Optional.empty();
        } catch (IOException | SecurityException failure) {
            throw new DataAccessException("Could not read the game save.", failure);
        }
    }
}
