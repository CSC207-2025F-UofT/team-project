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