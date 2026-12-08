package data_access;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.json.JSONArray;
import org.json.JSONObject;

import entity.Location;
import use_case.LocationDataAccessInterface;

/**
 * Reads the campus buildings from a JSON file in the resources folder
 * (locations.json), once, when this object is created. The order in the
 * file is the order on the map.
 */
public class JsonLocationDataAccessObject implements LocationDataAccessInterface {

    private final Map<String, Location> locations = new LinkedHashMap<String, Location>();

    /** @param fileName the JSON file in the resources folder, e.g. "locations.json" */
    public JsonLocationDataAccessObject(String fileName) {
        JSONObject root = new JSONObject(readFile(fileName));
        JSONArray array = root.getJSONArray("locations");
        for (int i = 0; i < array.length(); i++) {
            Location location = readLocation(array.getJSONObject(i));
            if (locations.put(location.getId(), location) != null) {
                throw new IllegalStateException(fileName + ": location " + location.getId()
                        + " appears twice");
            }
        }
    }

    @Override
    public Location getLocation(String locationId) {
        return locations.get(locationId);
    }

    @Override
    public List<Location> getAllLocations() {
        return new ArrayList<Location>(locations.values());
    }

    private String readFile(String fileName) {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (stream == null) {
                throw new IllegalStateException("Could not find the location file: " + fileName);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not read the location file: " + fileName, ex);
        }
    }

    private Location readLocation(JSONObject json) {
        Set<Integer> openDays = new TreeSet<Integer>();
        JSONArray days = json.optJSONArray("openDays");
        if (days != null) {
            for (int i = 0; i < days.length(); i++) {
                openDays.add(days.getInt(i));
            }
        }
        return new Location(
                json.getString("id"),
                json.getString("name"),
                json.optString("description", ""),
                openDays,
                json.optBoolean("closedInBadWeather", false),
                readStrings(json.optJSONArray("npcIds")),
                readStrings(json.optJSONArray("pickupItemIds")));
    }

    private List<String> readStrings(JSONArray array) {
        List<String> strings = new ArrayList<String>();
        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                strings.add(array.getString(i));
            }
        }
        return strings;
    }
}
