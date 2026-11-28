package interface_adapters.flashcard_studying;

public class FlashcardStudyingState {
    private String deckTitle = "";
    private String text = "";
    private String error = "";
    private String title = "Time to review!";

    public String getText() {
        return text;
    }


    public String getDeckTitle() {
        return deckTitle;
    }

    public String getError() {
        return error;
    }

    public String getTitle() {
        return title;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setDeckTitle(String title) {
        this.deckTitle = title;
    }

    public void setError(String error) {
        this.error = error;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}

