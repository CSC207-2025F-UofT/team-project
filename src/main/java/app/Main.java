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
                    .addViewGraphUseCase()
                    .addSignupUseCase()
                    .addLoginUseCase()
                    .addMoodInputUseCase()
                    .addProductivityUseCase()
                    .addMemoryTestView()
                    .addMemoryTestUseCase()
                    .addAttentionTestView()
                    .addAttentionTestUseCase()
                    .addTestSelectionView()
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
