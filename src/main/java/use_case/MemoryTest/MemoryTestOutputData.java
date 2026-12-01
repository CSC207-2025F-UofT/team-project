package use_case.MemoryTest;

import java.util.List;

/**
 * The Output Data for the Memory Test Use Case.
 */
public class MemoryTestOutputData {

    private final String username;
    private final int score;
    private final int totalWords;
    private final List<String> correctWords;
    private final List<String> missedWords;

    private MemoryTestOutputData(MemoryTestOutputDataBuilder builder) {
        this.username = builder.username;
        this.score = builder.score;
        this.totalWords = builder.totalWords;
        this.correctWords = builder.correctWords;
        this.missedWords = builder.missedWords;
    }

    public String getUsername() {
        return username;
    }

    public int getScore() {
        return score;
    }

    public int getTotalWords() {
        return totalWords;
    }

    public List<String> getCorrectWords() {
        return correctWords;
    }

    public List<String> getMissedWords() {
        return missedWords;
    }

    /**
     * The Output data Builder for the Memory Test Use Case.
     */
    public static class MemoryTestOutputDataBuilder {

        private final String username;

        private int score;
        private int totalWords;
        private List<String> correctWords;
        private List<String> missedWords;

        public MemoryTestOutputDataBuilder(String username) {
            this.username = username;
        }

        public MemoryTestOutputDataBuilder score(int score) {
            this.score = score;
            return this;
        }

        public MemoryTestOutputDataBuilder totalWords(int totalWords) {
            this.totalWords = totalWords;
            return this;
        }

        public MemoryTestOutputDataBuilder correctWords(List<String> correctWords) {
            this.correctWords = correctWords;
            return this;
        }

        public MemoryTestOutputDataBuilder missedWords(List<String> missedWords) {
            this.missedWords = missedWords;
            return this;
        }

        public MemoryTestOutputData build() {
            return new MemoryTestOutputData(this);
        }
    }
}
