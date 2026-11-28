package use_case.meal_generator;

import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.List;

public interface TheMealDbRecipeGateway {
    List<JsonObject> findRecipes(List<String> terms, List<String> areas)
            throws IOException, InterruptedException;
}
