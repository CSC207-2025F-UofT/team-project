package use_case.chat_with_pet;

public interface ChatWithPetOutputBoundary {
    void prepareSuccessView(String conversationId, String petName,
                            String message, String reply);

    void prepareFailView(String conversationId, String message, String errorMessage);

    void prepareClearedView(String conversationId);
}
