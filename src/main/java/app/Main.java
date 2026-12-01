package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new AppBuilder()
                    .addDemoUser()
                    .addLoginUseCase()
                    .addLoginView()
                    .addLoggedInView()
                    .build();
            frame.setVisible(true);
        });
    }
}