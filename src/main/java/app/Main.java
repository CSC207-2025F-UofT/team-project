package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addLoginView()
                .addRegisterView()
                .addConfirmEmailView()
                .addLoginUseCase()
                .addRegisterUseCase()
                .addConfirmEmailUseCase()
                .build();

        application.setSize(1000, 1000);
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
