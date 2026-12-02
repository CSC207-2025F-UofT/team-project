package use_case.favorite_recipe;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Collections;

public class FavoriteRecipeOutputData {

    private final Map<String, String> favorites;
    private final String message;

    public FavoriteRecipeOutputData(
            Map<String, String> favorites,
            String message) {

        this.favorites = Collections.unmodifiableMap(
                new LinkedHashMap<>(favorites));
        this.message = message;
    }

    public Map<String, String> getFavorites() {
        return favorites;
    }

    public String getMessage() {
        return message;
    }
}
