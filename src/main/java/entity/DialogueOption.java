package entity;

/**
 * One thing the player can say back to a character.
 *
 * An option does one of two things:
 *   1. it ends the conversation, and its Outcome is what happens to the
 *      player (for example Sanity +10); or
 *   2. it keeps the conversation going by leading to another node. Then
 *      nextNodeId says which node, and the Outcome is not used.
 */
public class DialogueOption {

    private final String id;
    private final String text;
    private final Outcome outcome;
    private final String nextNodeId;

    /** An option that ends the conversation with this outcome. */
    public DialogueOption(String id, String text, Outcome outcome) {
        this(id, text, outcome, null);
    }

    /**
     * @param nextNodeId the node this option leads to, or null if the
     *                   option ends the conversation
     */
    public DialogueOption(String id, String text, Outcome outcome, String nextNodeId) {
        this.id = id;
        this.text = text;
        this.outcome = outcome;
        this.nextNodeId = nextNodeId;
    }

    public String getId() {
        return id;
    }

    /** The words shown on the button, e.g. "Complain about the prices". */
    public String getText() {
        return text;
    }

    /** What happens to the player when they pick this option and it ends the conversation. */
    public Outcome getOutcome() {
        return outcome;
    }

    /** The node this option leads to, or null if it ends the conversation. */
    public String getNextNodeId() {
        return nextNodeId;
    }

    /** True if picking this option keeps the conversation going. */
    public boolean leadsToAnotherNode() {
        return nextNodeId != null;
    }
}
