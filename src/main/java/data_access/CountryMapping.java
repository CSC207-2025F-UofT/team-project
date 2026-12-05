package data_access;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

/** Translates between TheMealDB labels and the ISO alpha-3 codes used by passports. */
public final class CountryMapping {
    private final Map<String, String> namesByCode = new LinkedHashMap<>();
    private final Map<String, String> areasByCode = new LinkedHashMap<>();
    private final Map<String, String> codesByName = new LinkedHashMap<>();
    private final Map<String, String> codesByArea = new LinkedHashMap<>();
    private final Map<String, String> regionsByCode = new LinkedHashMap<>();

    /**
     * Loads the bundled country_mapping.json.
     *
     * @throws IllegalStateException if the file is missing
     */
    public CountryMapping() {
        try (InputStream input =
                CountryMapping.class.getResourceAsStream("/country_mapping.json")) {
            if (input == null) {
                throw new IllegalStateException("Missing bundled country_mapping.json");
            }
            JSONArray rows = new JSONArray(new JSONTokener(input));
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                String code = row.getString("countryCode");
                String name = row.getString("name");
                String area = row.getString("area");
                final String region = row.getString("region");
                namesByCode.put(code, name);
                areasByCode.put(code, area);
                codesByName.put(name, code);
                // Labels such as "Dominican" need an explicit country to disambiguate them.
                codesByArea.merge(area, code, (existing, added) -> "");
                regionsByCode.put(code, region);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not read bundled country_mapping.json", ex);
        }
    }

    /**
     * Supplies country labels for selection and display.
     *
     * @return a read-only map from ISO alpha-3 code to country name
     */
    public Map<String, String> getCountryNamesByCode() {
        return Collections.unmodifiableMap(namesByCode);
    }

    public Map<String, String> getRegionByCode() {
        return Collections.unmodifiableMap(regionsByCode);
    }

    String areaFor(String countryCode) {
        return areasByCode.get(countryCode);
    }

    /**
     * Looks up the display name for a country.
     *
     * @param countryCode ISO alpha-3 country code
     * @return the country name, or null for an unknown code
     */
    String countryNameFor(String countryCode) {
        return namesByCode.get(countryCode);
    }

    /**
     * Uses the explicit country name when present. A blank name permits lookup by an unambiguous
     * area.
     *
     * @param name explicit country name from the recipe, or a blank string
     * @param area TheMealDB area label used when the country name is blank
     * @return the mapped country code, or null if the lookup fails
     */
    String countryCodeFor(String name, String area) {
        if (!name.isBlank()) {
            return codesByName.get(name);
        }
        String code = codesByArea.getOrDefault(area, "");
        return code.isEmpty() ? null : code;
    }
}
