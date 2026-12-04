package use_case.add_mood;
import entities.CognitiveData;

import java.time.*;

public class AddMoodOutputData {
    private final String username;
    private final LocalDate date;
    private final String mood;

    public AddMoodOutputData(LocalDate date, String username){
        this.mood = "none";
        this.date = date;
        this.username = username;
    }
    public AddMoodOutputData(String username, LocalDate date, String mood){
        this.username = username;
        this.date = date;
        this.mood = mood;
    }

    public String getMood() {return this.mood;}
    public LocalDate getDate() {return this.date;}
    public String getUsername() {return this.username;}

    public static interface MoodDataAccessInterface {
        CognitiveData[] getCognitiveData(String username);

        void updateMood(String username, LocalDate date, String mood);
    }
}
