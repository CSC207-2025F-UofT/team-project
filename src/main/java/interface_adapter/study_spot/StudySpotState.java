package interface_adapter.study_spot;

/**
 * What the race screen shows once a race has been judged. With an empty
 * result the screen is waiting for a new race to start.
 *
 * Mutable on purpose (like the other state classes): the presenter fills
 * it in and the view reads it.
 */
public class StudySpotState {

    private String result = "";
    private String message = "";
    private long reactionTime = 0;
    private String error = "";

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public long getReactionTime() {
        return reactionTime;
    }

    public void setReactionTime(long reactionTime) {
        this.reactionTime = reactionTime;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
