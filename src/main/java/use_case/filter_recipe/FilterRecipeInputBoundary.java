package use_case.filter_recipe;
import java.util.*;

public interface FilterRecipeInputBoundary {
    void execute(FilterRecipeInputData inputData);
    List<String> getAvailableAreas();
}
