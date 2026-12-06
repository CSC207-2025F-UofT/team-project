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
import java.security.MessageDigest;
import software.amazon.awssdk.services.dynamodb.model.DeleteItemRequest;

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

    private static final String APPLICATIONS_INDEX =
            "AdopterApplicationsIndex";

    // Formating Request
    @Override
    public void handleRequest(
            InputStream input,
            OutputStream output,
            Context context
    ) throws IOException {

        Map<String, Object> result;

        try {
            // 1. Parse incoming event
            JsonObject event = JsonParser.parseString(
                    new String(
                            input.readAllBytes(),
                            StandardCharsets.UTF_8)
            ).getAsJsonObject();

            // 2. Validate requestContext
            if (!event.has("requestContext")
                    || !event.get("requestContext").isJsonObject()) {
                throw new IllegalArgumentException(
                        "Missing or invalid requestContext.");
            }

            JsonObject requestContext =
                    event.getAsJsonObject("requestContext");

            // 3. Validate HTTP context
            if (!requestContext.has("http")
                    || !requestContext.get("http").isJsonObject()) {
                throw new IllegalArgumentException(
                        "Missing requestContext.http. "
                                + "Expected API Gateway payload version 2.0.");
            }

            JsonObject http =
                    requestContext.getAsJsonObject("http");

            // 4. Retrieve HTTP method and path
            String method = required(http, "method");
            String path = required(event, "rawPath");

            // 5. Safely retrieve stage
            String stage = "";

            if (requestContext.has("stage")
                    && !requestContext.get("stage").isJsonNull()) {
                stage = requestContext.get("stage").getAsString();
            }

            // 6. Normalize path
            if (!stage.isBlank()
                    && !"$default".equals(stage)
                    && path.startsWith("/" + stage + "/")) {

                path = path.substring(stage.length() + 1);
            }

            // 7. Log request information
            context.getLogger().log(
                    "Method: " + method + "\n");

            context.getLogger().log(
                    "Normalized path: " + path + "\n");

            context.getLogger().log(
                    "Stage: " + stage + "\n");

            // 8. Parse request body safely
            String body = event.has("body")
                    && !event.get("body").isJsonNull()
                    ? event.get("body").getAsString()
                    : "{}";

            if (body.isBlank()) {
                body = "{}";
            }

            if (event.has("isBase64Encoded")
                    && !event.get("isBase64Encoded").isJsonNull()
                    && event.get("isBase64Encoded").getAsBoolean()) {

                body = new String(
                        Base64.getDecoder().decode(body),
                        StandardCharsets.UTF_8);
            }

            JsonObject requestBody =
                    JsonParser.parseString(body).getAsJsonObject();

            // 9. Execute the requested route
            result = route(method, path, requestBody, event);

        } catch (IllegalArgumentException
                 | IllegalStateException
                 | com.google.gson.JsonParseException e) {

            result = response(400,
                    Map.of("message",
                            e.getMessage() == null
                                    ? "Invalid request."
                                    : e.getMessage()));

        } catch (ResourceNotFoundException e) {

            result = response(404,
                    Map.of("message", e.getMessage()));

        } catch (ConditionalCheckFailedException e) {

            result = response(409,
                    Map.of("message",
                            "Application cannot be removed. "
                                    + "It may not belong to you "
                                    + "or is no longer pending."));

        } catch (Exception e) {

            context.getLogger().log(
                    "Lambda error: " + e + "\n");

            result = response(500,
                    Map.of("message",
                            "Internal server error."));
        }

        output.write(
                GSON.toJson(result)
                        .getBytes(StandardCharsets.UTF_8));
    }


    // Routes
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

        if (method.equals("GET")
                && path.equals("/pets")) {
            return getAllPets();
        }

        if (method.equals("GET")
                && path.matches("/pets/[^/]+")) {

            String petId = decode(
                    path.substring("/pets/".length()));

            return getPet(petId);
        }

        if (method.equals("DELETE")
                && path.matches("/pets/[^/]+")) {

            if (!isAdminAuthorized(event)) {
                return response(403, Map.of(
                        "message", "Admin authorization required."
                ));
            }

            String petId = decode(
                    path.substring("/pets/".length()));

            return removePet(petId);
        }

        if (method.equals("GET")
                && path.equals("/admin/applications")) {

            if (!isAdminAuthorized(event)) {
                return response(403, Map.of(
                        "message", "Admin authorization required."
                ));
            }

            return getAllApplications();
        }

        if (method.equals("PATCH")
                && path.matches("/admin/applications/[^/]+")) {

            if (!isAdminAuthorized(event)) {
                return response(403, Map.of(
                        "message", "Admin authorization required."
                ));
            }

            String applicationId = decode(
                    path.substring("/admin/applications/".length()));

            return reviewApplication(applicationId, body);
        }

        return response(404,
                Map.of("message", "Route not found."));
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
    // GET ALL PETS INFORMATION
    // GET /pets
    // ================================================
    private Map<String, Object> getAllPets() {

        List<Map<String, Object>> pets = new ArrayList<>();

        ScanRequest request = ScanRequest.builder()
                .tableName(PETS_TABLE)
                .build();

        for (ScanResponse page : DYNAMO.scanPaginator(request)) {

            for (Map<String, AttributeValue> item : page.items()) {
                pets.add(toSimpleMap(item));
            }
        }

        return response(200, pets);
    }

    // ================================================
    // GET PETS
    // GET /pets/[^/]+
    // ================================================

    private Map<String, Object> getPet(String petId) {

        Map<String, AttributeValue> item = DYNAMO.getItem(
                GetItemRequest.builder()
                        .tableName(PETS_TABLE)
                        .key(Map.of(
                                "petId",
                                stringValue(petId)))
                        .build()
        ).item();

        if (item == null || item.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Pet not found.");
        }

        return response(200, toSimpleMap(item));
    }

    // ================================================
// REMOVE PET
// DELETE /pets/{petId}
// ================================================

    private Map<String, Object> removePet(String petId) {
        try {
            DYNAMO.deleteItem(
                    DeleteItemRequest.builder()
                            .tableName(PETS_TABLE)
                            .key(Map.of(
                                    "petId", stringValue(petId)))
                            .conditionExpression("attribute_exists(#id)")
                            .expressionAttributeNames(Map.of("#id", "petId"))
                            .build()
            );

            return response(200, Map.of(
                    "success", true,
                    "petId", petId
            ));
        } catch (ConditionalCheckFailedException e) {
            return response(404, Map.of(
                    "message", "Pet not found."
            ));
        }
    }

    /**
     * Verifies the admin API token before allowing privileged operations.
     */
    // ================================================
// GET ALL APPLICATIONS (ADMIN)
// GET /admin/applications
// ================================================

    private Map<String, Object> getAllApplications() {
        List<Map<String, Object>> applications = new ArrayList<>();

        ScanRequest request = ScanRequest.builder()
                .tableName(APPLICATIONS_TABLE)
                .build();

        for (ScanResponse page : DYNAMO.scanPaginator(request)) {
            for (Map<String, AttributeValue> item : page.items()) {
                applications.add(toSimpleMap(item));
            }
        }

        return response(200, applications);
    }

    // ================================================
// REVIEW APPLICATION (ADMIN)
// PATCH /admin/applications/{applicationId}
// ================================================

    private Map<String, Object> reviewApplication(
            String applicationId,
            JsonObject body
    ) {
        String status = required(body, "status");

        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            return response(400, Map.of(
                    "message", "Invalid review status."
            ));
        }

        try {
            DYNAMO.updateItem(
                    UpdateItemRequest.builder()
                            .tableName(APPLICATIONS_TABLE)
                            .key(Map.of(
                                    "applicationId",
                                    stringValue(applicationId)))
                            .updateExpression("SET #s = :decision")
                            .conditionExpression(
                                    "attribute_exists(applicationId) AND #s = :pending")
                            .expressionAttributeNames(Map.of(
                                    "#s", "status"))
                            .expressionAttributeValues(Map.of(
                                    ":decision", stringValue(status),
                                    ":pending", stringValue("PENDING")))
                            .build()
            );

            return response(200, Map.of(
                    "success", true,
                    "applicationId", applicationId,
                    "status", status
            ));

        } catch (ConditionalCheckFailedException e) {
            return response(409, Map.of(
                    "message", "Application does not exist or is no longer pending."
            ));
        }
    }

    private boolean isAdminAuthorized(JsonObject event) {
        String expectedToken = System.getenv("ADMIN_API_TOKEN");

        if (expectedToken == null || expectedToken.isBlank()) {
            return false;
        }

        if (!event.has("headers") || !event.get("headers").isJsonObject()) {
            return false;
        }

        JsonObject headers = event.getAsJsonObject("headers");

        for (var header : headers.entrySet()) {
            if ("Authorization".equalsIgnoreCase(header.getKey())
                    && header.getValue().isJsonPrimitive()
                    && header.getValue().getAsJsonPrimitive().isString()) {

                String expected = "Bearer " + expectedToken;
                String received = header.getValue().getAsString();

                return MessageDigest.isEqual(
                        expected.getBytes(StandardCharsets.UTF_8),
                        received.getBytes(StandardCharsets.UTF_8)
                );
            }
        }

        return false;
    }



    // ================================================
    // HELPER METHODS
    // ================================================

    private static AttributeValue stringValue(String value) {
        return AttributeValue.builder().s(value).build();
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
            Map<String, AttributeValue> item) {

        Map<String, Object> result = new HashMap<>();

        item.forEach((key, value) -> {

            if (value.s() != null) {
                result.put(key, value.s());
            } //accepts Strings
            else if (value.n() != null) {
                result.put(
                        key,
                        new java.math.BigDecimal(value.n()));
            } //accepts numbers
            else if (value.bool() != null) {
                result.put(key, value.bool());
            } //accepts booleans
            else if (Boolean.TRUE.equals(value.nul())) {
                result.put(key, null);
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

    private static class ResourceNotFoundException
            extends RuntimeException {

        ResourceNotFoundException(String message) {
            super(message);
        }
    }
}