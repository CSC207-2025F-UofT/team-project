package use_case.add_mood;

public interface AddMoodInputBoundary {
    void execute(AddMoodInputData addMoodInputData);
    void switchToHomeScreen();
}
