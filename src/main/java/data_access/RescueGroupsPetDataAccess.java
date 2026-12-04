package data_access;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;

import entity.Pet;
import use_case.browse_pets.BrowsePetsDataAccessInterface;

/** Reads the RescueGroups Toronto-area cat feed into memory for the current session. */
public final class RescueGroupsPetDataAccess implements BrowsePetsDataAccessInterface {
    private static final String SEARCH = "https://api.rescuegroups.org/v5/public/animals/search/available/cats/"
            + "?include=orgs,pictures,colors&sort=animals.distance"
            + "&fields%5Banimals%5D=name,ageString,ageGroup,birthDate,breedString,breedPrimary,sex,coatLength,"
            + "colorDetails,descriptionText,summary,pictureThumbnailUrl,isAdoptionPending,isCurrentVaccinations,"
            + "isAltered,isMicrochipped,isSpecialNeeds,specialNeedsDetails"
            + "&fields%5Borgs%5D=name,url&fields%5Bpictures%5D=large,small,original,order&limit=100&page=";
    private static final String MEDIA_TYPE = "application/vnd.api+json";
    private static final int TIMEOUT_MS = 10_000;
    private static final int MAX_RESPONSE_BYTES = 8_000_000;

    private final String apiKey;
    private final DeepSeekProfileEditor editor;
    private volatile List<Pet> pets = List.of();

    /** Opens a feed using a key supplied outside the repository. */
    public RescueGroupsPetDataAccess(String apiKey) {
        this(apiKey, new DeepSeekProfileEditor(null, null));
    }

    /** Opens a feed with optional description editing for approved rescues. */
    public RescueGroupsPetDataAccess(String apiKey, DeepSeekProfileEditor editor) {
        this.apiKey = apiKey == null ? "" : apiKey.strip();
        this.editor = editor;
    }

    @Override
    public List<Pet> getAvailablePets() {
        return pets;
    }

    /** Reports whether the app can authenticate with RescueGroups. */
    public boolean isConfigured() {
        return !apiKey.isEmpty();
    }

    /**
     * Loads the current listings, keeping the prior results if a page fails. Call off the UI thread.
     * @throws IOException if RescueGroups cannot supply the listings
     */
    public void refresh() throws IOException {
        final Map<String, Pet> results = new LinkedHashMap<>();
        final RescueGroupsProfileEditor editorForRefresh = editor.forRefresh();
        int page = 1;
        int totalPages;
        try {
            do {
                final JSONObject response = request(page);
                for (Pet pet : RescueGroupsPetMapper.read(response, editorForRefresh)) {
                    results.putIfAbsent(pet.getId(), pet);
                }
                totalPages = response.getJSONObject("meta").getInt("pages");
                page++;
            } while (page <= totalPages);
        } catch (JSONException exception) {
            throw new IOException("RescueGroups returned invalid listing data.", exception);
        }
        pets = List.copyOf(results.values());
    }

    private JSONObject request(int page) throws IOException {
        final HttpURLConnection connection = (HttpURLConnection) URI.create(SEARCH + page).toURL().openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Authorization", apiKey);
        connection.setRequestProperty("Content-Type", MEDIA_TYPE);
        connection.setRequestProperty("Accept", MEDIA_TYPE);
        connection.setDoOutput(true);
        try {
            try (OutputStream output = connection.getOutputStream()) {
                output.write(searchBody().toString().getBytes(StandardCharsets.UTF_8));
            }
            final int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("RescueGroups returned HTTP " + status + ".");
            }
            try (InputStream input = connection.getInputStream()) {
                final byte[] bytes = input.readNBytes(MAX_RESPONSE_BYTES + 1);
                if (bytes.length > MAX_RESPONSE_BYTES) {
                    throw new IOException("The RescueGroups response exceeded the size limit.");
                }
                return new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            }
        } finally {
            connection.disconnect();
        }
    }

    static JSONObject searchBody() {
        final JSONObject radius = new JSONObject().put("coordinates", "43.6532,-79.3832").put("miles", 50);
        return new JSONObject().put("data", new JSONObject().put("filterRadius", radius));
    }
}
