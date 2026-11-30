package view.components;

/** What the views need to show one card: its id and its two sides. Keeps the views free of entities. */
public class CardSummary {
    private final int id;
    private final String question;
    private final String answer;

    public CardSummary(int id, String question, String answer) {
        this.id = id;
        this.question = question == null ? "" : question;
        this.answer = answer == null ? "" : answer;
    }

    public int getId()          { return id; }
    public String getQuestion() { return question; }
    public String getAnswer()   { return answer; }
}