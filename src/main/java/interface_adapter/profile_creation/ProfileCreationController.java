package interface_adapter.profile_creation;

import java.util.ArrayList;
import java.util.List;

import use_case.profile_creation.ProfileInputBoundary;
import use_case.profile_creation.ProfileInputData;

public class ProfileCreationController {

    private final ProfileInputBoundary profileInputBoundary;

    public ProfileCreationController(ProfileInputBoundary profileInputBoundary) {
        this.profileInputBoundary = profileInputBoundary;
    }

    /**
     * Executes the profile creation use case.
     * The view passes raw text, and this method converts it.
     */
    public void execute(String name, String price, ArrayList<String> program, String year,
                        ArrayList<String> courses, String description, String contact) {
        final ProfileInputData inputData = new ProfileInputData(
                name,
                parseWholeNumber(price),
                program,
                parseWholeNumber(year),
                new ArrayList<>(courses),
                description,
                contact);
        profileInputBoundary.execute(inputData);
    }

    /**
     * Goes back to the student home screen without saving.
     */
    public void switchToStudentLoggedInView() {
        profileInputBoundary.switchToStudentLoggedInView();
    }

    private int parseWholeNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        }
        catch (NumberFormatException e) {
            return 0;
        }
    }

    public void switchToTutorLoggedInView() { profileInputBoundary.switchToTutorLoggedInView(); }
}