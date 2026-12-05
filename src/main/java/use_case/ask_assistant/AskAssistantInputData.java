package use_case.ask_assistant;

public class AskAssistantInputData {
    private final String prompt;

    public AskAssistantInputData(String prompt) {
        this.prompt = prompt;
    }

    public String getPrompt() {
        return prompt;
    }
}
