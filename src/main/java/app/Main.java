package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final JFrame application = new AppBuilder()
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

                    // must be last
                    .addGetDataUseCase()
                    .build();

            application.pack();
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
