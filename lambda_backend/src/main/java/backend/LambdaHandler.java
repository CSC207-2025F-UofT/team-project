package backend;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestStreamHandler;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

public class LambdaHandler implements RequestStreamHandler {

    private static final Gson GSON = new Gson();

    private static final DynamoDbClient DYNAMO =
            DynamoDbClient.builder()
                    .region(Region.US_EAST_2)
                    .build();

    private static final String ACCOUNTS_TABLE =
            System.getenv().getOrDefault("ACCOUNTS_TABLE", "Accounts");

    private static final String PETS_TABLE =
            System.getenv().getOrDefault("PETS_TABLE", "Pets");

    private static final String APPLICATIONS_TABLE =
            System.getenv().getOrDefault(
                    "APPLICATIONS_TABLE", "Applications");

    // DynamoDB items must be under 400 KB; keep the picture well below that.
    private static final int MAX_IMAGE_CHARS = 300_000;

    private static final String APPLICATIONS_INDEX =
            "AdopterApplicationsIndex";

    @Override
    public void handleRequest(
            InputStream input,
            OutputStream output,
            Context context
    ) throws IOException {

        JsonObject event = JsonParser.parseString(
                new String(input.readAllBytes(), StandardCharsets.UTF_8)
        ).getAsJsonObject();

        String method = event.getAsJsonObject("requestContext")
                .getAsJsonObject("http")
                .get("method").getAsString();

        String path = event.get("rawPath").getAsString();

        JsonObject requestContext =
                event.getAsJsonObject("requestContext");

// Safely read the stage. It might not exist in a test event.
        String stage = "";

        if (requestContext.has("stage")
                && !requestContext.get("stage").isJsonNull()) {
            stage = requestContext.get("stage").getAsString();
        }

// Normalize the path only when the stage prefix is actually present.
        if (!stage.isBlank()
                && !"$default".equals(stage)
                && path.startsWith("/" + stage + "/")) {

            path = path.substring(stage.length() + 1);
        }

        String body = event.has("body")
                && !event.get("body").isJsonNull()
                ? event.get("body").getAsString()
                : "{}";

        JsonObject requestBody =
                JsonParser.parseString(body).getAsJsonObject();

        Map<String, Object> result;

        try {
            result = route(method, path, requestBody, event);
        }
        catch (IllegalArgumentException e) {
            result = response(400,
                    Map.of("message", e.getMessage()));
        }
        catch (ResourceNotFoundException e) {
            result = response(404,
                    Map.of("message", e.getMessage()));
        }
        catch (ConflictException e) {
            result = response(409,
                    Map.of("message", e.getMessage()));
        }
        catch (ConditionalCheckFailedException e) {
            result = response(409,
                    Map.of("message",
                            "Application cannot be removed. "
                                    + "It may not belong to you or is no longer pending."));
        }
        catch (Exception e) {
            context.getLogger().log(
                    "Lambda error: " + e.getMessage());

            result = response(500,
                    Map.of("message", "Internal server error."));
        }

        output.write(
                GSON.toJson(result).getBytes(StandardCharsets.UTF_8)
        );
    }

    private Map<String, Object> route(
            String method,
            String path,
            JsonObject body,
            JsonObject event
    ) {

        if (method.equals("POST")
                && path.equals("/applications")) {
            return submitApplication(body);
        }

        if (method.equals("GET")
                && path.matches("/adopters/[^/]+/applications")) {

            String username = decode(path.split("/")[2]);

            return getAdopterApplications(username);
        }

        if (method.equals("GET")
                && path.matches("/applications/[^/]+")) {

            String id = decode(
                    path.substring("/applications/".length()));

            return getApplication(id);
        }

        if (method.equals("DELETE")
                && path.matches("/applications/[^/]+")) {

            String id = decode(
                    path.substring("/applications/".length()));

            JsonObject headers = event.has("headers")
                    ? event.getAsJsonObject("headers")
                    : new JsonObject();

            String username = headers.has("x-adopter-username")
                    ? headers.get("x-adopter-username").getAsString()
                    : "";

            return cancelApplication(id, username);
        }

        // ---------- Adopters (used by signup + login) ----------

        if (method.equals("POST")
                && path.equals("/adopters")) {
            return createAdopter(body);
        }

        // Must come AFTER the "/adopters/{username}/applications" check above.
        if (method.equals("GET")
                && path.matches("/adopters/[^/]+")) {

            String username = decode(
                    path.substring("/adopters/".length()));

            return getAdopter(username);
        }

        // ---------- Pets (used by add pet, remove pet, gallery) ----------

        if (method.equals("GET")
                && path.equals("/pets")) {
            return getAllPets();
        }

        if (method.equals("POST")
                && path.equals("/pets")) {
            return createPet(body);
        }

        if (method.equals("GET")
                && path.matches("/pets/[^/]+")) {

            String petId = decode(
                    path.substring("/pets/".length()));

            return getPet(petId);
        }

        if (method.equals("DELETE")
                && path.matches("/pets/[^/]+")) {

            String petId = decode(
                    path.substring("/pets/".length()));

            return deletePet(petId);
        }

        return response(404,
                Map.of("message", "Route not found."));
    }

    // ================================================
    // ADOPTER ACCOUNTS
    // POST /adopters             body {"username", "passwordHash"}
    // GET  /adopters/{username}  -> {"username", "passwordHash"} or 404
    // Matches frameworks.data_access.ApiAdopterDataAccessObject
    // ================================================

    private Map<String, Object> createAdopter(
            JsonObject body
    ) {

        String username = required(body, "username");
        String passwordHash = required(body, "passwordHash");

        Map<String, AttributeValue> item = new HashMap<>();
        item.put("username", stringValue(username));
        item.put("passwordHash", stringValue(passwordHash));
        item.put("role", stringValue("ADOPTER"));
        item.put("createdAt", stringValue(Instant.now().toString()));

        try {
            DYNAMO.putItem(
                    PutItemRequest.builder()
                            .tableName(ACCOUNTS_TABLE)
                            .item(item)
                            .conditionExpression(
                                    "attribute_not_exists(username)")
                            .build()
            );
        }
        catch (ConditionalCheckFailedException e) {
            throw new ConflictException("Username already exists.");
        }

        return response(201, Map.of(
                "success", true,
                "username", username
        ));
    }

    private Map<String, Object> getAdopter(
            String username
    ) {

        if (username.isBlank()) {
            throw new IllegalArgumentException(
                    "Adopter username is required.");
        }

        Map<String, AttributeValue> item = DYNAMO.getItem(
                GetItemRequest.builder()
                        .tableName(ACCOUNTS_TABLE)
                        .key(Map.of(
                                "username", stringValue(username)))
                        .build()
        ).item();

        if (item == null || item.isEmpty()
                || !item.containsKey("passwordHash")) {
            throw new ResourceNotFoundException(
                    "Adopter not found.");
        }

        return response(200, Map.of(
                "username", item.get("username").s(),
                "passwordHash", item.get("passwordHash").s()
        ));
    }

    // ================================================
    // PETS
    // GET    /pets          -> [ {pet}, ... ]
    // GET    /pets/{petId}  -> {pet} or 404
    // POST   /pets          body {pet}
    // DELETE /pets/{petId}  -> 404 if not found
    // {pet} = {"petId", "name", "breed", "gender", "vaccinated",
    //          "age", "weight", "imageData"}
    // imageData = the picture as Base64 JPEG text
    // Matches frameworks.data_access.ApiPetDataAccessObject
    // ================================================

    private Map<String, Object> getAllPets() {

        List<Map<String, Object>> pets = new ArrayList<>();
        Map<String, AttributeValue> startKey = null;

        // A scan returns at most 1 MB per call, so keep going until done.
        do {
            ScanRequest.Builder request = ScanRequest.builder()
                    .tableName(PETS_TABLE);

            if (startKey != null) {
                request.exclusiveStartKey(startKey);
            }

            ScanResponse page = DYNAMO.scan(request.build());

            for (Map<String, AttributeValue> item : page.items()) {
                pets.add(toSimpleMap(item));
            }

            startKey = page.hasLastEvaluatedKey()
                    ? page.lastEvaluatedKey()
                    : null;
        } while (startKey != null && !startKey.isEmpty());

        // Body is a JSON array, which is what ApiPetDataAccessObject.getAll() expects.
        return response(200, pets);
    }

    private Map<String, Object> getPet(
            String petId
    ) {

        Map<String, AttributeValue> item = DYNAMO.getItem(
                GetItemRequest.builder()
                        .tableName(PETS_TABLE)
                        .key(Map.of(
                                "petId", stringValue(petId)))
                        .build()
        ).item();

        if (item == null || item.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Pet not found.");
        }

        return response(200, toSimpleMap(item));
    }

    private Map<String, Object> createPet(
            JsonObject body
    ) {

        String petId = required(body, "petId");

        Map<String, AttributeValue> item = new HashMap<>();
        item.put("petId", stringValue(petId));
        item.put("name", stringValue(required(body, "name")));
        item.put("breed", stringValue(required(body, "breed")));
        item.put("gender", stringValue(required(body, "gender")));
        item.put("vaccinated", AttributeValue.builder()
                .bool(Boolean.parseBoolean(
                        required(body, "vaccinated")))
                .build());
        item.put("age", numberValue(required(body, "age")));
        item.put("weight", numberValue(required(body, "weight")));

        // The picture itself, as Base64 JPEG text (the app shrinks it first).
        String imageData = required(body, "imageData");
        if (imageData.length() > MAX_IMAGE_CHARS) {
            throw new IllegalArgumentException(
                    "Picture is too large. Please choose a smaller one.");
        }
        item.put("imageData", stringValue(imageData));

        try {
            DYNAMO.putItem(
                    PutItemRequest.builder()
                            .tableName(PETS_TABLE)
                            .item(item)
                            .conditionExpression(
                                    "attribute_not_exists(petId)")
                            .build()
            );
        }
        catch (ConditionalCheckFailedException e) {
            throw new ConflictException(
                    "A pet with this ID already exists.");
        }

        return response(201, Map.of(
                "success", true,
                "petId", petId
        ));
    }

    private Map<String, Object> deletePet(
            String petId
    ) {

        try {
            DYNAMO.deleteItem(
                    DeleteItemRequest.builder()
                            .tableName(PETS_TABLE)
                            .key(Map.of(
                                    "petId", stringValue(petId)))
                            .conditionExpression(
                                    "attribute_exists(petId)")
                            .build()
            );
        }
        catch (ConditionalCheckFailedException e) {
            throw new ResourceNotFoundException(
                    "Pet not found.");
        }

        return response(200, Map.of(
                "success", true,
                "petId", petId
        ));
    }

    // ================================================
    // SUBMIT APPLICATION
    // POST /applications
    // ================================================

    private Map<String, Object> submitApplication(
            JsonObject body
    ) {

        String username = required(body, "adopterUsername");
        String petId = required(body, "petId");

        // Check adopter exists.

        Map<String, AttributeValue> adopter = DYNAMO.getItem(
                GetItemRequest.builder()
                        .tableName(ACCOUNTS_TABLE)
                        .key(Map.of(
                                "username", stringValue(username)))
                        .build()
        ).item();

        if (adopter == null || adopter.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Adopter not found.");
        }

        // Check pet exists.

        Map<String, AttributeValue> pet = DYNAMO.getItem(
                GetItemRequest.builder()
                        .tableName(PETS_TABLE)
                        .key(Map.of(
                                "petId", stringValue(petId)))
                        .build()
        ).item();

        if (pet == null || pet.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Pet not found.");
        }

        String applicationId =
                "APP-" + UUID.randomUUID();

        String submittedAt = Instant.now().toString();

        Map<String, AttributeValue> item = new HashMap<>();

        item.put("applicationId", stringValue(applicationId));
        item.put("adopterUsername", stringValue(username));
        item.put("petId", stringValue(petId));

        item.put("firstName",
                stringValue(required(body, "firstName")));

        item.put("lastName",
                stringValue(required(body, "lastName")));

        item.put("address",
                stringValue(required(body, "address")));

        item.put("email",
                stringValue(required(body, "email")));

        item.put("phone",
                stringValue(required(body, "phone")));

        item.put("reason",
                stringValue(required(body, "reason")));

        item.put("submittedAt", stringValue(submittedAt));
        item.put("status", stringValue("PENDING"));

        DYNAMO.putItem(
                PutItemRequest.builder()
                        .tableName(APPLICATIONS_TABLE)
                        .item(item)
                        .conditionExpression(
                                "attribute_not_exists(applicationId)")
                        .build()
        );

        return response(201, Map.of(
                "success", true,
                "applicationId", applicationId,
                "status", "PENDING",
                "submittedAt", submittedAt
        ));
    }

    // ================================================
    // TRACK APPLICATIONS
    // GET /adopters/{username}/applications
    // ================================================

    private Map<String, Object> getAdopterApplications(
            String username
    ) {

        if (username.isBlank()) {
            throw new IllegalArgumentException(
                    "Adopter username is required.");
        }

        QueryResponse result = DYNAMO.query(
                QueryRequest.builder()
                        .tableName(APPLICATIONS_TABLE)
                        .indexName(APPLICATIONS_INDEX)
                        .keyConditionExpression(
                                "adopterUsername = :username")
                        .expressionAttributeValues(Map.of(
                                ":username", stringValue(username)))
                        .scanIndexForward(false)
                        .build()
        );

        List<Map<String, Object>> applications =
                result.items().stream()
                        .map(this::toSimpleMap)
                        .toList();

        return response(200, Map.of(
                "applications", applications
        ));
    }

    // ================================================
    // GET ONE APPLICATION
    // GET /applications/{applicationId}
    // ================================================

    private Map<String, Object> getApplication(
            String applicationId
    ) {

        Map<String, AttributeValue> item = DYNAMO.getItem(
                GetItemRequest.builder()
                        .tableName(APPLICATIONS_TABLE)
                        .key(Map.of(
                                "applicationId",
                                stringValue(applicationId)))
                        .build()
        ).item();

        if (item == null || item.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Application not found.");
        }

        return response(200, toSimpleMap(item));
    }

    // ================================================
    // REMOVE APPLICATION
    // DELETE /applications/{applicationId}
    // ================================================

    private Map<String, Object> cancelApplication(
            String applicationId,
            String username
    ) {

        if (username.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing adopter identity.");
        }

        UpdateItemResponse result = DYNAMO.updateItem(
                UpdateItemRequest.builder()
                        .tableName(APPLICATIONS_TABLE)
                        .key(Map.of(
                                "applicationId",
                                stringValue(applicationId)))
                        .updateExpression(
                                "SET #s = :cancelled")
                        .conditionExpression(
                                "adopterUsername = :username "
                                        + "AND #s = :pending")
                        .expressionAttributeNames(Map.of(
                                "#s", "status"))
                        .expressionAttributeValues(Map.of(
                                ":cancelled",
                                stringValue("CANCELLED"),

                                ":pending",
                                stringValue("PENDING"),

                                ":username",
                                stringValue(username)))
                        .returnValues(ReturnValue.ALL_NEW)
                        .build()
        );

        return response(200, Map.of(
                "success", true,
                "applicationId", applicationId,
                "status", "CANCELLED"
        ));
    }

    // ================================================
    // HELPER METHODS
    // ================================================

    private static AttributeValue stringValue(String value) {
        return AttributeValue.builder().s(value).build();
    }

    private static AttributeValue numberValue(String value) {
        try {
            Double.parseDouble(value);
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Not a number: " + value);
        }
        return AttributeValue.builder().n(value).build();
    }

    private static String required(
            JsonObject body,
            String field
    ) {

        if (!body.has(field)
                || body.get(field).isJsonNull()
                || body.get(field).getAsString().isBlank()) {

            throw new IllegalArgumentException(
                    "Missing required field: " + field);
        }

        return body.get(field).getAsString();
    }

    private static String decode(String value) {
        return URLDecoder.decode(
                value, StandardCharsets.UTF_8);
    }

    private Map<String, Object> toSimpleMap(
            Map<String, AttributeValue> item
    ) {

        Map<String, Object> result = new HashMap<>();

        item.forEach((key, value) -> {

            if (value.s() != null) {
                result.put(key, value.s());
            }
            else if (value.n() != null) {
                result.put(key, value.n());
            }
            else if (value.bool() != null) {
                result.put(key, value.bool());
            }
        });

        return result;
    }

    private static Map<String, Object> response(
            int statusCode,
            Object body
    ) {

        return Map.of(
                "statusCode", statusCode,
                "headers", Map.of(
                        "Content-Type", "application/json"),
                "body", GSON.toJson(body),
                "isBase64Encoded", false
        );
    }

    private static class ConflictException
            extends RuntimeException {

        ConflictException(String message) {
            super(message);
        }
    }

    private static class ResourceNotFoundException
            extends RuntimeException {

        ResourceNotFoundException(String message) {
            super(message);
        }
    }
}