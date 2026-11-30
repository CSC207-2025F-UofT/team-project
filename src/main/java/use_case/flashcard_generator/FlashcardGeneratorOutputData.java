package use_case.flashcard_generator;

import entities.Deck;

/**
 * OutputData for flashcard generator use case.
 */
public class FlashcardGeneratorOutputData {
    private final String title;

    public FlashcardGeneratorOutputData(String title){
        this.title = title;
    }


    /**
     * Retrieved title of Deck
     * @return title of Deck Entity
     */
    public String getTitle() {return this.title;}
}
