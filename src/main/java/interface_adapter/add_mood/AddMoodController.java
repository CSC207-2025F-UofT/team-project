package interface_adapter.add_mood;
import use_case.add_mood.*;

public class AddMoodController {
    private final AddMoodInputBoundary moodInteractor;

    public AddMoodController(AddMoodInputBoundary moodInteractor){
        this.moodInteractor = moodInteractor;
    }

    // execute the code for the mood object
    public void execute(String username, String date, String mood){
        AddMoodInputData inputData = new AddMoodInputData(username, date, mood);
        moodInteractor.execute(inputData);
    }

    public void switchToHomeScreen() {
        moodInteractor.switchToHomeScreen();
    }
}
