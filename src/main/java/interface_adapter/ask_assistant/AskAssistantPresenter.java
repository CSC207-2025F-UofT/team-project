package interface_adapter.ask_assistant;

import use_case.ask_assistant.AskAssistantOutputBoundary;
import use_case.ask_assistant.AskAssistantOutputData;
import use_case.ask_assistant.AssistantDeck;

import java.util.List;

public class AskAssistantPresenter implements AskAssistantOutputBoundary {
    private final AskAssistantViewModel viewModel;

    public AskAssistantPresenter(AskAssistantViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareThinkingView(String prompt) {
        viewModel.addMessage(new ChatMessage(ChatMessage.Role.USER, prompt));
        viewModel.setWaiting(true);
    }

    @Override
    public void prepareSuccessView(AskAssistantOutputData outputData) {
        viewModel.addMessage(new ChatMessage(ChatMessage.Role.ASSISTANT, outputData.getAnswer()));
        viewModel.setWaiting(false);
    }

    @Override
    public void prepareFailView(String error) {
        viewModel.addMessage(new ChatMessage(ChatMessage.Role.ERROR, error));
        viewModel.setWaiting(false);
    }

    @Override
    public void prepareNewChatView() {
        viewModel.clear();
    }

    @Override
    public void prepareDecksView(List<AssistantDeck> decks) {
        viewModel.setDecks(decks);
    }
}
