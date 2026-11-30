package use_case.flashcard_generator;

public interface FlashcardGeneratorOutputBoundary {

    void prepareFailView(String errorMessage);
    void prepareSuccessView(FlashcardGeneratorOutputData output);
    }

