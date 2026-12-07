package interface_adapter.Search_exercise;

import java.util.List;

public class SearchExerciseState {

    private List<String> exerciseSearchResults;

    private String viewCaller;

    public List<String> getExerciseSearchResults() {
        return exerciseSearchResults;
    }

    public void setExerciseSearchResults(List<String> exerciseSearchResults) {
        this.exerciseSearchResults = exerciseSearchResults;
    }

    public String getViewCaller() {
        return viewCaller;
    }

    public void setViewCaller(String viewCaller) {
        this.viewCaller = viewCaller;
    }
}
