package use_case.ask_assistant;

/** A deck the user can ask the assistant about (just what the chooser needs to show). */
public class AssistantDeck {
    private final int id;
    private final String name;
    private final int cardCount;

    public AssistantDeck(int id, String name, int cardCount) {
        this.id = id;
        this.name = name;
        this.cardCount = cardCount;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCardCount() {
        return cardCount;
    }
}
