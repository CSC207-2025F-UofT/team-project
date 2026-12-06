package frameworks.data_access;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import entity.Pet;
import use_case.add_pet.AddPetDataAccessInterface;
import use_case.filter_pets.FilterPetsDataAccessInterface;
import use_case.remove_pet.RemovePetDataAccessInterface;

/**
 * Stores pets on the AWS backend instead of a CSV file.
 * Implements the same interfaces as FilePetDataAccessObject,
 * so the Add Pet and Remove Pet interactors don't change at all.
 *
 * Endpoints (change the paths here if the backend uses different ones):
 *   GET    /pets          -> [ {pet}, {pet}, ... ]
 *   GET    /pets/{petId}  -> {pet}, or 404 if not found
 *   POST   /pets          body {pet}
 *   DELETE /pets/{petId}  -> 404 if not found
 *
 * {pet} = {"petId", "name", "breed", "gender", "vaccinated", "age", "weight", "imagePath"}
 * (same fields as the columns in pets.csv)
 */
public class ApiPetDataAccessObject implements AddPetDataAccessInterface, RemovePetDataAccessInterface, FilterPetsDataAccessInterface {
    private static final String PETS_PATH = "/pets";

    private final ApiClient apiClient;

    public ApiPetDataAccessObject(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @Override
    public List<Pet> getAllPets() {
        return getAll();
    }

    @Override
    public boolean existsById(String petId) {
        return get(petId) != null;
    }

    @Override
    public void save(Pet pet) {
        try {
            apiClient.post(PETS_PATH, toJson(pet).toString());
        }
        catch (IOException e) {
            throw new UncheckedIOException("Could not save pet " + pet.getPetId(), e);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while saving pet", e);
        }
    }

    @Override
    public boolean removeById(String petId) {
        try {
            String adminToken = System.getenv("ADMIN_API_TOKEN");

            if (adminToken == null || adminToken.isBlank()) {
                throw new IllegalStateException("Admin API token is not configured.");
            }

            apiClient.deleteAsAdmin(PETS_PATH + "/" + encode(petId));
            return true;
        }
        catch (ApiException e) {
            if (e.isNotFound()) {
                return false;
            }
            throw new UncheckedIOException("Could not remove pet " + petId, e);
        }
        catch (IOException e) {
            throw new UncheckedIOException("Could not remove pet " + petId, e);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while removing pet", e);
        }
    }

    /** Returns the pet with this id, or null if the server says it doesn't exist (404). */
    public Pet get(String petId) {
        try {
            return fromJson(JsonParser.parseString(
                    apiClient.get(PETS_PATH + "/" + encode(petId))).getAsJsonObject());
        }
        catch (ApiException e) {
            if (e.isNotFound()) {
                return null;
            }
            throw new UncheckedIOException("Could not load pet " + petId, e);
        }
        catch (IOException e) {
            throw new UncheckedIOException("Could not load pet " + petId, e);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while loading pet", e);
        }
    }

    /** Returns all pets. The pet gallery can use this. */
    public List<Pet> getAll() {
        try {
            final JsonArray array = JsonParser.parseString(apiClient.get(PETS_PATH)).getAsJsonArray();
            final List<Pet> pets = new ArrayList<>();
            for (JsonElement element : array) {
                pets.add(fromJson(element.getAsJsonObject()));
            }
            return pets;
        }
        catch (IOException e) {
            throw new UncheckedIOException("Could not load pets", e);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while loading pets", e);
        }
    }

    private static JsonObject toJson(Pet pet) {
        final JsonObject obj = new JsonObject();
        obj.addProperty("petId", pet.getPetId());
        obj.addProperty("name", pet.getName());
        obj.addProperty("breed", pet.getBreed());
        obj.addProperty("gender", pet.getGender());
        obj.addProperty("vaccinated", pet.isVaccinated());
        obj.addProperty("age", pet.getAge());
        obj.addProperty("weight", pet.getWeight());
        obj.addProperty("imagePath", pet.getImagePath());
        return obj;
    }

    // updated fromJson using the Default methods to prevent NullPointException when fields are null in
    // actual AWS backend response
    // otherwise it fails to retrieve pets.
    private static Pet fromJson(JsonObject obj) {
        return new Pet(
                // setting default values (in case the field is missing or null)
                getStringOrDefault(obj, "petId", ""), // return "" if petId is missing/ null
                getStringOrDefault(obj, "name", ""),
                getStringOrDefault(obj, "breed", ""),
                getStringOrDefault(obj, "gender", ""),
                getBooleanOrDefault(obj, "vaccinated", false),
                getIntOrDefault(obj, "age", 0),
                getDoubleOrDefault(obj, "weight", 0.0),
                getStringOrDefault(obj, "imagePath", "")
        );
    }

    // extract as String when the key exists and is not JSON null. otherwise use defaultValue
    private static String getStringOrDefault(JsonObject obj, String key, String defaultValue) {
        // checks if the key exist and its value isn't Json null.
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString(); // return value as string
        }
        // return the default value when the value is missing or null.
        return defaultValue;
    }

    private static int getIntOrDefault(JsonObject obj, String key, int defaultValue) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsInt();
        }
        return defaultValue;
    }

    private static double getDoubleOrDefault(JsonObject obj, String key, double defaultValue) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsDouble();
        }
        return defaultValue;
    }

    private static boolean getBooleanOrDefault(JsonObject obj, String key, boolean defaultValue) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsBoolean();
        }
        return defaultValue;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
}