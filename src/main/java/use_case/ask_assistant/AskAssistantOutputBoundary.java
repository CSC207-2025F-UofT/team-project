package use_case.ask_assistant;

import java.util.List;

public interface AskAssistantOutputBoundary {
    /** The question was accepted and the assistant is working on it. */
    void prepareThinkingView(String prompt);

    void prepareSuccessView(AskAssistantOutputData outputData);

    void prepareFailView(String error);

    /** The conversation was cleared. */
    void prepareNewChatView();

    /** The decks the user can choose to ask about. */
    void prepareDecksView(List<AssistantDeck> decks);
}
