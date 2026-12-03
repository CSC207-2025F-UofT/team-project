package UseCases.Core;

public class MatchedCandidate {
    private final UserContainer candidate;
    private final Integer score;

    public MatchedCandidate(UserContainer candidate, Integer score) {
        this.candidate = candidate;
        this.score = score;
    }

    public UserContainer getCandidate() {
        return candidate;
    }

    public Integer getScore() {
        return score;
    }
}
