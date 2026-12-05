package use_case.ask_assistant;

public interface AskAssistantDataAccessInterface {
    /**
     * Sends one question to the assistant.
     *
     * @param prompt                 the user's question
     * @param previousConversationId the id from the previous reply, or null to start a new conversation
     * @throws AskAssistantException if no answer could be obtained
     */
    AssistantReply ask(String prompt, String previousConversationId);
}
