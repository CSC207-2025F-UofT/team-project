package use_case.ask_assistant;

public class AskAssistantInteractor implements AskAssistantInputBoundary {
    private final AskAssistantDataAccessInterface dataAccess;
    private final AskAssistantOutputBoundary presenter;

    private final Object lock = new Object();
    private String conversationId;      // the assistant's id for the chat so far; null means a fresh chat
    private int chatNumber;             // bumped by startNewChat(), so a late answer to the old chat is dropped

    public AskAssistantInteractor(AskAssistantDataAccessInterface dataAccess,
                                  AskAssistantOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(AskAssistantInputData inputData) {
        final String prompt = inputData.getPrompt() == null ? "" : inputData.getPrompt().trim();
        if (prompt.isEmpty()) {
            return;                                   // nothing to ask
        }

        final String previousId;
        final int chat;
        synchronized (lock) {
            previousId = conversationId;
            chat = chatNumber;
        }

        presenter.prepareThinkingView(prompt);
        try {
            final AssistantReply reply = dataAccess.ask(prompt, previousId);
            synchronized (lock) {
                if (chat != chatNumber) {
                    return;                           // the user started a new chat meanwhile: drop this answer
                }
                conversationId = reply.getConversationId();
            }
            presenter.prepareSuccessView(new AskAssistantOutputData(reply.getText()));
        } catch (AskAssistantException exception) {
            fail(chat, exception.getMessage());
        } catch (RuntimeException exception) {
            exception.printStackTrace();
            fail(chat, "Something went wrong while asking the assistant. Please try again.");
        }
    }

    @Override
    public void startNewChat() {
        synchronized (lock) {
            conversationId = null;
            chatNumber++;
        }
        presenter.prepareNewChatView();
    }

    private void fail(int chat, String message) {
        synchronized (lock) {
            if (chat != chatNumber) {
                return;
            }
        }
        presenter.prepareFailView(message);
    }
}
