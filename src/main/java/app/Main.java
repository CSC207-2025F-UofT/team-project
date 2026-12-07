package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addStudentLoggedInView()
                .addTutorLoggedInView()
                .addProfileCreationView()
                .addLoggedInUseCase()
                .addProfileCreationUseCase()
                .addLeaveReviewUseCase()
                .addEditReviewUseCase()
                .build();
        application.pack();
        application.setVisible(true);
    }
}