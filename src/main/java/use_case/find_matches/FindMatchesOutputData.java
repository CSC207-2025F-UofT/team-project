package use_case.find_matches;

import java.util.List;

public class FindMatchesOutputData {

    public record MatchData(String userName, double similarityPercentage) {
    }

    private final List<MatchData> matches;
    private final String libraryName;

    public FindMatchesOutputData(List<MatchData> matches,
                                 String libraryName) {
        this.matches = List.copyOf(matches);
        this.libraryName = libraryName;
    }

    public List<MatchData> getMatches() {
        return matches;
    }

    public String getLibraryName() {
        return libraryName;
    }
}