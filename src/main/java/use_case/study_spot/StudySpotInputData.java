package use_case.study_spot;

public class StudySpotInputData {

    private final long reactionTime;
    private final boolean earlyClick;

    public StudySpotInputData(long reactionTime, boolean earlyClick) {
        this.reactionTime = reactionTime;
        this.earlyClick = earlyClick;
    }

    public long getReactionTime() {
        return reactionTime;
    }

    public boolean isEarlyClick() {
        return earlyClick;
    }
}
