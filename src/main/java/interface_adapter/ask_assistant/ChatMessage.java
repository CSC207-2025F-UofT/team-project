package interface_adapter.ask_assistant;

/** One bubble in the conversation. Immutable. */
public final class ChatMessage {
    public enum Role { USER, ASSISTANT, ERROR }

    private final Role role;
    private final String text;

    public ChatMessage(Role role, String text) {
        this.role = role;
        this.text = text;
    }

    public Role getRole() {
        return role;
    }

    public String getText() {
        return text;
    }
}
