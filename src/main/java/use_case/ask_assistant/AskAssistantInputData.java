package use_case.ask_assistant;

public class AskAssistantInputData {
    private final String prompt;
    private final Integer deckId;      // the deck the question is about, or null for a general question

    public AskAssistantInputData(String prompt) {
        this(prompt, null);
    }

    public AskAssistantInputData(String prompt, Integer deckId) {
        this.prompt = prompt;
        this.deckId = deckId;
    }

    public String getPrompt() {
        return prompt;
    }

    public Integer getDeckId() {
        return deckId;
    }
}
