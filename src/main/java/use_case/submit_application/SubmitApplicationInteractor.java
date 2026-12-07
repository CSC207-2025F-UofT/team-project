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

        // Validate input data
        if (inputData == null) {
            fail("Application information is missing.");
            return;
        }

        final String username = clean(inputData.getAdopterUsername());
        final String petID = clean(inputData.getPetID());
        final String firstName = clean(inputData.getFirstName());
        final String lastName = clean(inputData.getLastName());
        final String address = clean(inputData.getAddress());
        final String email = clean(inputData.getEmail());
        final String phone = clean(inputData.getPhone());
        final String reason = clean(inputData.getReason());

        // Validate required fields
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

        // Create cleaned input data
        final SubmitApplicationInputData cleanedInputData =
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

        // Submit application through API
        final SubmitApplicationOutputData outputData;

        try {
            outputData = dataAccess.submit(cleanedInputData);

        } catch (IllegalStateException e) {
            fail(e.getMessage());
            return;
        }
        catch (RuntimeException e) {
            fail("Unable to submit application.");
            return;
        }

        presenter.prepareSuccessView(outputData);
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private void fail(String message) {
        presenter.prepareFailView(message);
    }
}

