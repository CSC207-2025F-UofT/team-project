package use_case.take_quiz;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TakeQuizResultOutputData {
    private final String matchedLibraryId;
    private final String matchedLibraryName;
    private final Map<String, Integer> scoresByLibraryName;
    private final List<Integer> chosenIndices;
    private final List<String> matchedLibraryDescriptions;

    public TakeQuizResultOutputData(String matchedLibraryId,
                                    String matchedLibraryName,
                                    List<String> matchedLibraryDescriptions,
                                    Map<String, Integer> scoresByLibraryName,
                                    List<Integer> chosenIndices) {
        this.matchedLibraryId = matchedLibraryId;
        this.matchedLibraryName = matchedLibraryName;
        this.scoresByLibraryName = new LinkedHashMap<>(scoresByLibraryName);
        this.chosenIndices = List.copyOf(chosenIndices);
        this.matchedLibraryDescriptions = List.copyOf(matchedLibraryDescriptions);
    }

    public String getMatchedLibraryName() {
        return matchedLibraryName;
    }

    public String getMatchedLibraryId() {
        return matchedLibraryId;
    }

    public Map<String, Integer> getScoresByLibraryName() {
        return scoresByLibraryName;
    }

    public List<Integer> getChosenIndices() {
        return chosenIndices;
        }

    public List<String> getMatchedLibraryDescriptions() {
        return matchedLibraryDescriptions;
    }
}
