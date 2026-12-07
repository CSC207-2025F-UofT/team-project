package entity;

/**
 * One page of the intro: a short title and what the don says on it.
 * The text may contain {name}, which stands for the player's username.
 */
public class IntroPage {

    private final String title;
    private final String text;

    public IntroPage(String title, String text) {
        this.title = title;
        this.text = text;
    }

    public String getTitle() {
        return title;
    }

    public String getText() {
        return text;
    }
}
