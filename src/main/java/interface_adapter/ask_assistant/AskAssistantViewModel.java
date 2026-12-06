package interface_adapter.ask_assistant;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import use_case.ask_assistant.AssistantDeck;

import java.util.List;

/**
 * The conversation shown on the assistant screen. The presenter changes it from a background thread
 * and the view reads it on the UI thread, so every access to the state goes through the lock.
 */
public class AskAssistantViewModel {
    public static final String CHAT_CHANGED = "assistantChatChanged";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    private final List<ChatMessage> messages = new ArrayList<>();
    private final List<AssistantDeck> decks = new ArrayList<>();
    private boolean waiting;
    private int chatGeneration; // bumped when the conversation is cleared
    private int version;

    public void addMessage(ChatMessage message) {
        synchronized (this) {
            messages.add(message);
        }
        fireChanged();
    }

    public void setWaiting(boolean waiting) {
        synchronized (this) {
            this.waiting = waiting;
        }
        fireChanged();
    }

    public void setDecks(List<AssistantDeck> newDecks) {
        synchronized (this) {
            decks.clear();
            decks.addAll(newDecks);
        }
        fireChanged();
    }

    /** The decks the user can choose to ask about. */
    public synchronized List<AssistantDeck> getDecks() {
        return new ArrayList<>(decks);
    }

    public void clear() {
        synchronized (this) {
            messages.clear();
            waiting = false;
            chatGeneration++;
        }
        fireChanged();
    }

    /** A copy of the messages so far, oldest first. */
    public synchronized List<ChatMessage> getMessages() {
        return new ArrayList<>(messages);
    }

    /** True while the assistant is working on an answer. */
    public synchronized boolean isWaiting() {
        return waiting;
    }

    /**
     * Changes each time the conversation is cleared, so the view can tell "new chat" from "new
     * message".
     */
    public synchronized int getChatGeneration() {
        return chatGeneration;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }

    private void fireChanged() {
        final int newVersion;
        synchronized (this) {
            newVersion = ++version;
        }
        support.firePropertyChange(CHAT_CHANGED, null, newVersion); // old value null: always fires
    }
}
