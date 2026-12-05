package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppBuilder appBuilder = new AppBuilder();
            JFrame application = appBuilder
                    .addHomeView()
                    .addCanvasView()
                    .addCommunityView()
                    .addFreeDrawUseCase()
                    .addImportImageUseCase()
                    .addPublishProjectUseCase()
                    .addBrowseCommunityUseCase()
                    .build();

            application.setVisible(true);
        });
    }
}
