package use_case.ask_assistant;

public interface AskAssistantInputBoundary {
    /**
     * Asks the assistant a question. Blocks until the answer arrives, so call it off the UI thread.
     */
    void execute(AskAssistantInputData inputData);

    /** Forgets the conversation so far: the next question starts from scratch. */
    void startNewChat();

    /** Looks up the decks the signed-in user can ask about, for the deck chooser. */
    void loadDecks();
}
