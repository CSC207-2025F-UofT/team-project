package app;

import javax.swing.JFrame;

/**
 * Starts Sweater Weather: builds every screen with AppBuilder and opens the window.
 */

public class Main {
    public static void main(String[] args) {
        AppBuilder appBuilder = new AppBuilder();

        JFrame application = appBuilder
                .addWelcomeView()
                .addSignUpView()
                .addSignUpUseCase()
                .addLoginView()
                .addLoginUseCase()
                .addProfileView()
                .addProfileUseCase()
                .addAddClothingView()
                .addAddClothingUseCase()
                .addQuestionnaireView()
                .addGeneratedOutfitResultsView()
                .addAlgorithmUseCase()
                .addSaveOutfitView()
                .addViewClosetView()
                .build();
//        application.pack();
//        application.setMinimumSize(new Dimension(760, 800));
        application.setLocationRelativeTo(null);
        application.setVisible(true);

    }
}
