package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.text.ParseException;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final JFrame application;
                application = new AppBuilder()
                        .addSignupView()
                        .addLoginView()
                        .addLoggedinView()
                        .addMoodInputView()
                        .addProductivityInputView()
                        .addViewGraphView()
                        .addMemoryTestView()
                        .addAttentionTestView()
                        .addTestSelectionView()

                        .addSignupUseCase()
                        .addLoginUseCase()
                        .addMoodInputUseCase()
                        .addProductivityUseCase()
                        .addViewGraphUseCase()
                        .addMemoryTestUseCase()
                        .addAttentionTestUseCase()
                        .addTestSelectionUseCase()

                        .addLoggedInUseCase()

                        .addDataFetchUseCase()
                        .addDataFetchView()
                        .addGraphUseCase()
                        .addAttentionView()
                        .addMemoryView()
                        .addMoodView()
                        .addLoggedInUseCase()
                        .addGraphNavigation()
                        .addBackNavigationAtt()
                        .build();


            application.pack();
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
