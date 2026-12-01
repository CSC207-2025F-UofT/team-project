package interface_adapter.chat_with_pet;

/** What the chat box shows for one conversation. */
public class PetChatState {

    private final StringBuilder transcript = new StringBuilder();
    private String pendingMessage = "";
    private String failedMessage = "";
    private String errorMessage = "";

    public String getTranscript() {
        return transcript.toString();
    }

    public void appendLine(String line) {
        transcript.append(line).append('\n');
    }

    public void clearTranscript() {
        transcript.setLength(0);
    }

    public String getPendingMessage() {
        return pendingMessage;
    }

    public void setPendingMessage(String pendingMessage) {
        this.pendingMessage = pendingMessage;
    }

    public String getFailedMessage() {
        return failedMessage;
    }

    public void setFailedMessage(String failedMessage) {
        this.failedMessage = failedMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
