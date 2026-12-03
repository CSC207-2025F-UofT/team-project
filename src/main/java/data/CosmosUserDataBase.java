package data;

import com.azure.cosmos.CosmosClientBuilder;
import com.azure.cosmos.CosmosContainer;
import com.azure.cosmos.CosmosException;
import com.azure.cosmos.models.CosmosItemRequestOptions;
import com.azure.cosmos.models.PartitionKey;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import entity.User;
import uses.signup.SignupDataAccessInterface;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

/**
 * Loads and saves users in an Azure Cosmos DB (NoSQL) container partitioned by {@code /id}.
 * Each user is one document holding the username and outfits. Passwords are not stored.
 * All methods throw {@link CosmosException} if the database cannot be reached.
 */
public final class CosmosUserDataBase implements SignupDataAccessInterface {
    private static final int NOT_FOUND = 404;

    private final CosmosContainer container;

    /**
     * Connects to the given Cosmos DB container.
     * @param endpoint the account endpoint
     * @param key the account key
     * @param databaseName the database name
     * @param containerName the container holding the users
     */
    public CosmosUserDataBase(String endpoint, String key, String databaseName,
                              String containerName) {
        this.container = new CosmosClientBuilder().endpoint(endpoint).key(key).buildClient()
                .getDatabase(databaseName).getContainer(containerName);
    }

    @Override
    public boolean existsByName(String username) {
        return load(username).isPresent();
    }

    /**
     * Loads the user with the given username.
     * @param username the exact, case-sensitive username
     * @return the user, or empty if there is none
     */
    public Optional<User> load(String username) {
        String id = documentId(username);
        try {
            JsonNode document = container.readItem(
                    id, new PartitionKey(id), JsonNode.class).getItem();
            return Optional.of(fromDocument(document));
        } catch (CosmosException exception) {
            if (exception.getStatusCode() == NOT_FOUND) {
                return Optional.empty();
            }
            throw exception;
        }
    }

    /** Saves the user, replacing any stored user with the same username. */
    @Override
    public void save(User user) {
        ObjectNode document = toDocument(user);
        container.upsertItem(document, new PartitionKey(document.get("id").asText()),
                new CosmosItemRequestOptions());
    }

    /** Encoded because Cosmos ids may not contain characters such as '/', '?' or '#'. */
    static String documentId(String username) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(username.getBytes(StandardCharsets.UTF_8));
    }

    static ObjectNode toDocument(User user) {
        ObjectNode document = JsonNodeFactory.instance.objectNode();
        document.put("id", documentId(user.getUsername()));
        document.put("username", user.getUsername());
        ObjectNode outfits = document.putObject("outfits");
        for (String outfitName : user.getOutfitNames()) {
            ArrayNode productIds = outfits.putArray(outfitName);
            user.getOutfitItemIds(outfitName).forEach(productIds::add);
        }
        return document;
    }

    static User fromDocument(JsonNode document) {
        HashMap<String, HashSet<String>> outfits = new HashMap<>();
        Iterator<Map.Entry<String, JsonNode>> fields = document.path("outfits").fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> outfit = fields.next();
            HashSet<String> productIds = new HashSet<>();
            outfit.getValue().forEach(productId -> productIds.add(productId.asText()));
            outfits.put(outfit.getKey(), productIds);
        }
        return User.reconstitute(document.path("username").asText(), outfits);
    }
}
