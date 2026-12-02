package uses.signup;

import entity.User;
import entity.UserFactory;

public class SignupInteractor implements SignupInputBoundary {

    private final SignupDataAccessInterface userRepository;
    private final SignupOutputBoundary outputBoundary;
    private final UserFactory userFactory;

    public SignupInteractor(SignupDataAccessInterface userRepository,
                            SignupOutputBoundary outputBoundary,
                            UserFactory userFactory) {
        this.userRepository = userRepository;
        this.outputBoundary = outputBoundary;
        this.userFactory = userFactory;
    }

    @Override
    public void execute(SignupInputData inputData) {
        if (inputData.getUsername() == null || inputData.getUsername().isBlank()) {
            outputBoundary.prepareFailView("Username cannot be empty.");
            return;
        }
        if (inputData.getPassword() == null || inputData.getPassword().length() < 3) {
            outputBoundary.prepareFailView("Password must be at least 3 characters.");
            return;
        }
//        if (userRepository.existsByName(inputData.getUsername())) {
//            outputBoundary.prepareFailView("Username taken.");
//            return;
//        }

        User newUser = userFactory.createNewUser(inputData.getUsername());

        // User saved = userRepository.save(
        //        new User(java.util.UUID.randomUUID().toString(), inputData.getEmail()));

        SignupOutputData outputData = new SignupOutputData(newUser.getUsername());

        outputBoundary.prepareSuccessView(outputData);
    }
}