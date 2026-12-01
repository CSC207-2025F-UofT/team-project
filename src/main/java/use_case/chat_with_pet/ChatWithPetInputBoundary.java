package use_case.chat_with_pet;

public interface ChatWithPetInputBoundary {
    void execute(ChatWithPetInputData inputData);

    void clear(String conversationId);
}
