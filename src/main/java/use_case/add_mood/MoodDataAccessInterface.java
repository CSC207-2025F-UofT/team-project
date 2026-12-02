package use_case.add_mood;

import entities.CognitiveData;

import java.time.LocalDate;
import java.util.List;

public interface MoodDataAccessInterface {
    public List<CognitiveData> fetchByUsername(String username);

    void updateMood(String username, LocalDate date, String mood);
}
