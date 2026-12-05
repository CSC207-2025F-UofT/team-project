package app;

import javax.swing.*;
import java.io.IOException;

public class Main {

    public static void main(String[] args) throws IOException {

        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addLoginView()
                .addSignupView()
                .addDashboardView()
                .addCreatePredictionView()
                .addLoginUseCase()
                .addSignupUseCase()
                .addCreatePredictionUseCase()
                .addDeletePredictionUseCase()
                .addFetchPredictionsUseCase()
                .startup();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}