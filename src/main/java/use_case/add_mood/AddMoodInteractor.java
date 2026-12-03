package use_case.add_mood;
import entities.CognitiveData;

import java.time.LocalDate;
import java.util.List;

/**
 * The Add Mood Interactor
 */
public class AddMoodInteractor implements AddMoodInputBoundary{
    private final MoodDataAccessInterface moodDataAccessInterface;
    private final AddMoodOutputBoundary presenter;

    /**
     * The class constructor
     */
    public AddMoodInteractor(MoodDataAccessInterface moodDataAccessInterface, AddMoodOutputBoundary addMoodOutputBoundary) {
        this.moodDataAccessInterface = moodDataAccessInterface;
        this.presenter = addMoodOutputBoundary;
    }

    @Override
    public void execute(AddMoodInputData moodInputData){
        //Get the input data from our InputData object
        final String username = moodInputData.getUsername();
        final String string_date = moodInputData.getDate();
        final String mood = moodInputData.getMood();
        //Temporary LocalDate object
        LocalDate date = LocalDate.now();

        /**
         * Check that the date is valid
         */

        // Check that the date actually exists
        String[] date_break_down = string_date.split("/");

        // If the date does not follow the structure of a date in any way, ask them to retry
        if (date_break_down.length != 3) {
            presenter.prepareInvalidDateView("The date you entered is invalid. Please try again!");
            return;
        }
        else {
            // There are three items separated by / in the list
            // Check that they are all integers
            int[] date_break_down_ints = new int[3];
            try {
                for (int i = 0; i < 3; i +=1) {
                    date_break_down_ints[i] = Integer.parseInt(date_break_down[i]); // Convert the string of ints into a list of ints
                }
            }
            catch (NumberFormatException| NullPointerException e){
                // This means that they did not enter a list of integers
                presenter.prepareInvalidDateView("The date you entered is invalid. Please try again!");
                return; // stop running the execution so that the user can retry putting in a date.
            }

            // Now we have a list of three ints that should be in the format (date; month; year)
            // We will check that this is the case

            //Check that the year is valid (Because the program is being used in 2026, we aren't going to have them add data that is from several years ago
            if (date_break_down_ints[2] < 2026 || LocalDate.now().getYear() < date_break_down_ints[2]) {
                // This means that the date they are adding their mood for a year before the program was created, or they are adding their mood for a time that is in the future (we don't want them to add future moods)
                presenter.prepareInvalidDateView("The date you entered is invalid. Please try again!");
                return;
            } else if (date_break_down_ints[1] < 1 || date_break_down_ints[1] > 12) {
                // The month value that they added falls outside the range of [1, 12]
                presenter.prepareInvalidDateView("The date you entered is invalid. Please try again!");
                return;
            } else if (date_break_down_ints[0] < 1 || date_break_down_ints[0] > 31) {
                // The date they have added falls outside the range of [1, 31]
                presenter.prepareInvalidDateView("The date you entered is invalid. Please try again!");
                return;
            } else if (date_break_down_ints[1] == 2 && date_break_down_ints[0] > 29) {
                // The date they have added for February falls outside [1, 29] --> non gap years handled later
                presenter.prepareInvalidDateView("The date you entered is invalid. Please try again!");
                return;
            } else if (date_break_down_ints[1] == 2 && date_break_down_ints[2]%4 != 0 && date_break_down_ints[0] > 28) {
                // The date they have added for February falls outside [1, 28] for non gap years
                presenter.prepareInvalidDateView("The date you entered is invalid. Please try again!");
                return;
            } else if ((date_break_down_ints[1] == 4 || date_break_down_ints[1] == 6 || date_break_down_ints[1] == 9 ||
                    date_break_down_ints[1] == 11) && date_break_down_ints[0] > 30) {
                // They have entered an invalid date for a month that has 30 days
                presenter.prepareInvalidDateView("The date you entered is invalid. Please try again!");
                return;
            } else {
                // Turn this date to a LocalDate object
                date = LocalDate.of(date_break_down_ints[2], date_break_down_ints[1], date_break_down_ints[0]);

                // The date is correctly formatted - now we can check if there is a current mood entry for this date in
                // the cognitive data access object
                List<CognitiveData> cogData = this.moodDataAccessInterface.fetchByUsername(username);

                // Check if there are any entries for the date for that user
                for (CognitiveData cognitiveData: cogData){
                    if (cognitiveData.getDate().equals(date)) {
                        // Check if the cognitive data already has a mood input
                        if (!"none".equals(cognitiveData.getMood())){
                            // This means that the date has already been added
                            presenter.prepareExistingMoodView("You already have added"  +
                                    cognitiveData.getMood() + "mood for " + date.toString());
                            return;
                        }
                    }
                }
            }
        }

        // We have already validated the date and checked if the date was one they wanted to modify
        // Now all we have to do is call prepareSuccessView and add the data to the mood data access interface
        this.moodDataAccessInterface.updateMood(username, date, mood);
        presenter.prepareSuccessView(new AddMoodOutputData(mood, date, username));
    }

    public void switchToHomeScreen(){
        presenter.switchToHomeScreen();
    }
}
