package interface_adapter.favorite_recipe;

import java.util.Map;
import java.util.LinkedHashMap;

public class FavoriteRecipeState {

    private Map<String, String> favorites =
            new LinkedHashMap<>();

    private String message = "";
    private String errorMessage;

    public Map<String, String> getFavorites() {
        return favorites;
    }

    public void setFavorites(Map<String, String> favorites) {
        this.favorites = new LinkedHashMap<>(favorites);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
