package use_case.ask_assistant;

import entity.Deck;
import use_case.session.CurrentUserAccess;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AskAssistantInteractor implements AskAssistantInputBoundary {
    private final AskAssistantDataAccessInterface dataAccess;
    private final AskAssistantDeckAccess deckAccess;
    private final CurrentUserAccess currentUserAccess;
    private final AskAssistantOutputBoundary presenter;

    private final Object lock = new Object();
    private String conversationId;      // the assistant's id for the chat so far; null means a fresh chat
    private int chatNumber;             // bumped by startNewChat(), so a late answer to the old chat is dropped

    public AskAssistantInteractor(AskAssistantDataAccessInterface dataAccess,
                                  AskAssistantDeckAccess deckAccess,
                                  CurrentUserAccess currentUserAccess,
                                  AskAssistantOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.deckAccess = deckAccess;
        this.currentUserAccess = currentUserAccess;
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
            final String deckContext = inputData.getDeckId() == null ? null : readDeck(inputData.getDeckId());
            final AssistantReply reply = dataAccess.ask(prompt, previousId, deckContext);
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

    @Override
    public void loadDecks() {
        final List<AssistantDeck> choices = new ArrayList<>();
        final String username = currentUserAccess.getCurrentUserName();
        if (username != null && !username.isBlank()) {
            for (Deck deck : deckAccess.findDecksVisibleTo(username)) {
                choices.add(new AssistantDeck(deck.getId(), deck.getName(), deck.getCards().size()));
            }
        }
        presenter.prepareDecksView(choices);
    }

    /** The deck's cards as text, after checking that the user is allowed to use this deck. */
    private String readDeck(int deckId) {
        final Optional<Deck> found = deckAccess.findDeck(deckId);
        if (found.isEmpty()) {
            throw new AskAssistantException("That deck doesn't exist any more. Choose another deck and try again.");
        }
        final Deck deck = found.get();
        if (!deck.isPublic() && !canSee(deckId)) {
            throw new AskAssistantException("You don't have access to that deck.");
        }
        return DeckContext.describe(deck);
    }

    private boolean canSee(int deckId) {
        final String username = currentUserAccess.getCurrentUserName();
        if (username == null || username.isBlank()) {
            return false;
        }
        for (Deck deck : deckAccess.findDecksVisibleTo(username)) {
            if (deck.getId() == deckId) {
                return true;
            }
        }
        return false;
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
