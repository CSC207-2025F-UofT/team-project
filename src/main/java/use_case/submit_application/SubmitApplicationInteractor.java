
package use_case.submit_application;

public class SubmitApplicationInteractor
        implements SubmitApplicationInputBoundary {

    private final SubmitApplicationDataAccessInterface dataAccess;
    private final SubmitApplicationOutputBoundary presenter;

    public SubmitApplicationInteractor(
            SubmitApplicationDataAccessInterface dataAccess,
            SubmitApplicationOutputBoundary presenter) {

        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SubmitApplicationInputData inputData) {

        if (inputData == null) {
            presenter.prepareFailView(
                    "Application information is missing.");
            return;
        }

        String username = clean(inputData.getAdopterUsername());
        String petID = clean(inputData.getPetID());
        String firstName = clean(inputData.getFirstName());
        String lastName = clean(inputData.getLastName());
        String address = clean(inputData.getAddress());
        String email = clean(inputData.getEmail());
        String phone = clean(inputData.getPhone());
        String reason = clean(inputData.getReason());

        if (username.isEmpty()) {
            fail("You must log in before submitting an application.");
            return;
        }

        if (petID.isEmpty()) {
            fail("Pet ID is required.");
            return;
        }

        if (firstName.isEmpty()) {
            fail("First name is required.");
            return;
        }

        if (lastName.isEmpty()) {
            fail("Last name is required.");
            return;
        }

        if (address.isEmpty()) {
            fail("Address is required.");
            return;
        }

        if (email.isEmpty()) {
            fail("Email is required.");
            return;
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            fail("Please enter a valid email address.");
            return;
        }

        if (phone.isEmpty()) {
            fail("Phone number is required.");
            return;
        }

        if (reason.isEmpty()) {
            fail("Please explain why you want to adopt this pet.");
            return;
        }

        SubmitApplicationInputData cleanedData =
                new SubmitApplicationInputData(
                        username,
                        petID,
                        firstName,
                        lastName,
                        address,
                        email,
                        phone,
                        reason
                );

        try {
            SubmitApplicationOutputData outputData =
                    dataAccess.submit(cleanedData);

            if (outputData == null) {
                fail("The server returned an empty response.");
                return;
            }

            presenter.prepareSuccessView(outputData);

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    e.getMessage() == null
                            ? "Unable to submit application."
                            : e.getMessage()
            );
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private void fail(String message) {
        presenter.prepareFailView(message);
    }
}
