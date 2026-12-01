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
                    .addSignupUseCase()
                    .addLoginUseCase()
                    .addGetDataUseCase()
                    .addMoodInputUseCase()
                    .addProductivityUseCase()
                    .addViewGraphUseCase()
                    .addMemoryTestView()
                    .addMemoryTestUseCase()
                    .addAttentionTestView()
                    .addAttentionTestUseCase()
                    .addTestSelectionView()
                    .addTestSelectionUseCase()
                    .build();

            application.pack();
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
