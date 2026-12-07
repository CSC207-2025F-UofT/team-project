package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addSignupView()
                .addLoginView()
                .addLoggedInView()
                .addStudentLoggedInView()
                .addTutorLoggedInView()
                .addProfileCreationView()
                .addSignupUseCase()
                .addLoginUseCase()
                .addLogoutUseCase()
                .addLoggedInUseCase()
                .addProfileCreationUseCase()
                .addLeaveReviewUseCase()
                .addEditReviewUseCase()
                .build();
        application.pack();
        application.setVisible(true);
    }
}