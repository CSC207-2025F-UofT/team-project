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
import entity.Product;
import entity.User;
import entity.UserFactory;
import uses.login.LoginDataAccessInterface;
import uses.logout.LogoutDataAccessInterface;
import uses.saveUser.SaveUserDataAccessInterface;
import uses.signup.SignupDataAccessInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Loads and saves users in an Azure Cosmos DB (NoSQL) container partitioned by {@code /id}.
 * Each user is one document holding the username, password and outfits. The username is
 * the document id, which works because signup only allows characters Cosmos accepts in ids.
 * Outfits are stored as product IDs; when a user is loaded, the products are looked up
 * through a {@link ProductLookup}. Stored IDs that no longer match a catalog product are
 * dropped from the loaded user.
 * All methods throw {@link CosmosException} if the database cannot be reached.
 */
public final class CosmosUserDataBase implements SignupDataAccessInterface, LoginDataAccessInterface,
        SaveUserDataAccessInterface, LogoutDataAccessInterface {
    private static final int NOT_FOUND = 404;

    private final CosmosContainer container;
    private final UserFactory userFactory;
    private final ProductLookup productLookup;

    /**
     * Connects to the given Cosmos DB container.
     * @param endpoint the account endpoint
     * @param key the account key
     * @param databaseName the database name
     * @param containerName the container holding the users
     * @param userFactory rebuilds users from stored documents
     * @param productLookup loads the products in each user's outfits
     */
    public CosmosUserDataBase(String endpoint, String key, String databaseName,
                              String containerName, UserFactory userFactory,
                              ProductLookup productLookup) {
        this.userFactory = userFactory;
        this.productLookup = productLookup;
        this.container = new CosmosClientBuilder().endpoint(endpoint).key(key).buildClient()
                .getDatabase(databaseName).getContainer(containerName);
    }

    @Override
    public boolean existsByName(String username) {
        return readDocument(username).isPresent();
    }

    /**
     * Loads the user with the given username, including the products in their outfits.
     * @param username the exact, case-sensitive username
     * @return the user, or empty if there is none
     */
    public Optional<User> load(String username) {
        return readDocument(username)
                .map(document -> fromDocument(document, userFactory, productLookup));
    }

    private Optional<JsonNode> readDocument(String username) {
        try {
            return Optional.of(container.readItem(
                    username, new PartitionKey(username), JsonNode.class).getItem());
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
        return readDocument(username)
                .map(document -> document.path("password").asText().equals(password))
                .orElse(false);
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

    static User fromDocument(JsonNode document, UserFactory userFactory,
                             ProductLookup productLookup) {
        Map<String, List<String>> outfitIds = new HashMap<>();
        Set<String> allIds = new HashSet<>();
        Iterator<Map.Entry<String, JsonNode>> fields = document.path("outfits").fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> outfit = fields.next();
            List<String> productIds = new ArrayList<>();
            outfit.getValue().forEach(productId -> productIds.add(productId.asText()));
            outfitIds.put(outfit.getKey(), productIds);
            allIds.addAll(productIds);
        }

        Map<String, Product> productsById = new HashMap<>();
        if (!allIds.isEmpty()) {
            for (Product product : productLookup.findProductsByIds(allIds)) {
                productsById.put(product.getId(), product);
            }
        }

        Map<String, List<Product>> outfits = new HashMap<>();
        for (Map.Entry<String, List<String>> outfit : outfitIds.entrySet()) {
            List<Product> products = new ArrayList<>();
            for (String productId : outfit.getValue()) {
                Product product = productsById.get(productId);
                if (product != null) {
                    products.add(product);
                }
            }
            outfits.put(outfit.getKey(), products);
        }
        return userFactory.reconstitute(document.path("username").asText(),
                document.path("password").asText(), outfits);
    }
}
