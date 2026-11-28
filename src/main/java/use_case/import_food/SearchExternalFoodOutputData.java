package use_case.import_food;

import java.util.List;

public final class SearchExternalFoodOutputData {
    private final List<FoodSearchMatch> matches;

    public SearchExternalFoodOutputData(List<FoodSearchMatch> matches) {
        this.matches = List.copyOf(matches);
    }

    public List<FoodSearchMatch> getMatches() {
        return matches;
    }
}
