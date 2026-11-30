package use_case.MemoryTest;

import java.util.List;

/**
 * DAO Interface for the Memory Use Case; handles randomizing and generating words.
 */

public interface MemoryTestAccessInterface {

    /**
     * Checks if the given username exists.
     * @param count the amount of words to return
     * @return List<String> of words that are selected for user to memorize
     */

    List<String> getRandomWords(int count);
}
