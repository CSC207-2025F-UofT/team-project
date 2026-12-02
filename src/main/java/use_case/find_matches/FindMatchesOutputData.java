package use_case.find_matches;

import entity.Match;
import entity.Library;

import java.util.List;

public class FindMatchesOutputData {

    private final List<Match> matches;
    private final Library matchedLibrary;

    public FindMatchesOutputData(List<Match> matches,
                                 Library matchedLibrary) {
        this.matches = List.copyOf(matches);
        this.matchedLibrary = matchedLibrary;
    }

    public List<Match> getMatches() {
        return matches;
    }

    public Library getMatchedLibrary() {
        return matchedLibrary;
    }
}