package interface_adapter.game;

import entity.GuessResult;

import java.util.ArrayList;
import java.util.List;

/**
 * State for the Game View Model
 */
public class GameState {
    private String message = "";
    private int attemptsLeft = 0;
    private int score = 0;
    private boolean roundOver = false;

    private final List<String> imageURLs = new ArrayList<>();
    private int selectedImage;
    private final List<GuessResult> guessResults = new ArrayList<>();

    public List<GuessResult> getGuessResults() {
        return guessResults;
    }

    public void setGuessResults(List<GuessResult> results) {
        List<GuessResult> copy = new ArrayList<>(results);
        guessResults.clear();
        guessResults.addAll(copy);
    }

    public String getImageURL() {
        return imageURLs.isEmpty() ? "" : imageURLs.get(selectedImage);
    }

    public int getImageCount() {
        return imageURLs.size();
    }

    public int getSelectedImage() {
        return selectedImage;
    }

    public void addImageURL(String imageURL) {
        imageURLs.add(imageURL);
        selectImage(getImageCount() - 1);
    }

    public void selectImage(int index) {
        if (index >= 0 && index < imageURLs.size()) {
            selectedImage = index;
        }
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getAttemptsLeft() {
        return attemptsLeft;
    }

    public void setAttemptsLeft(int attemptsLeft) {
        this.attemptsLeft = attemptsLeft;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public boolean isRoundOver() {
        return roundOver;
    }

    public void setRoundOver(boolean roundOver) {
        this.roundOver = roundOver;
    }
}