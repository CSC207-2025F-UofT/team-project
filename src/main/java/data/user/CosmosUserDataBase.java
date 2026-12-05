package data.user;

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
import entity.UserFactory;
import uses.login.LoginDataAccessInterface;
import uses.signup.SignupDataAccessInterface;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

/**
 * Loads and saves users in an Azure Cosmos DB (NoSQL) container partitioned by {@code /id}.
 * Each user is one document holding the username, password and outfits. The username is
 * the document id, which works because signup only allows characters Cosmos accepts in ids.
 * All methods throw {@link CosmosException} if the database cannot be reached.
 */
public final class CosmosUserDataBase implements SignupDataAccessInterface, LoginDataAccessInterface {
    private static final int NOT_FOUND = 404;

    private final CosmosContainer container;
    private final UserFactory userFactory;

    /**
     * Connects to the given Cosmos DB container.
     * @param endpoint the account endpoint
     * @param key the account key
     * @param databaseName the database name
     * @param containerName the container holding the users
     * @param userFactory rebuilds users from stored documents
     */
    public CosmosUserDataBase(String endpoint, String key, String databaseName,
                              String containerName, UserFactory userFactory) {
        this.userFactory = userFactory;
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
        try {
            JsonNode document = container.readItem(
                    username, new PartitionKey(username), JsonNode.class).getItem();
            return Optional.of(fromDocument(document, userFactory));
        } catch (CosmosException exception) {
            if (exception.getStatusCode() == NOT_FOUND) {
                return Optional.empty();
            }
            throw exception;
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return load(username);
    }

    @Override
    public boolean verifyPassword(String username, String password) {
        return load(username).map(user -> user.getPassword().equals(password)).orElse(false);
    }

    /** Saves the user, replacing any stored user with the same username. */
    @Override
    public void save(User user) {
        ObjectNode document = toDocument(user);
        container.upsertItem(document, new PartitionKey(document.get("id").asText()),
                new CosmosItemRequestOptions());
    }

    static ObjectNode toDocument(User user) {
        ObjectNode document = JsonNodeFactory.instance.objectNode();
        document.put("id", user.getUsername());
        document.put("username", user.getUsername());
        document.put("password", user.getPassword());
        ObjectNode outfits = document.putObject("outfits");
        for (String outfitName : user.getOutfitNames()) {
            ArrayNode productIds = outfits.putArray(outfitName);
            user.getOutfitItemIds(outfitName).forEach(productIds::add);
        }
        return document;
    }

    static User fromDocument(JsonNode document, UserFactory userFactory) {
        HashMap<String, HashSet<String>> outfits = new HashMap<>();
        Iterator<Map.Entry<String, JsonNode>> fields = document.path("outfits").fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> outfit = fields.next();
            HashSet<String> productIds = new HashSet<>();
            outfit.getValue().forEach(productId -> productIds.add(productId.asText()));
            outfits.put(outfit.getKey(), productIds);
        }
        return userFactory.reconstitute(document.path("username").asText(),
                document.path("password").asText(), outfits);
    }
}
