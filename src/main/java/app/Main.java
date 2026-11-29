package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("API Key exists: " +
                (System.getenv("MAILJET_API_KEY") != null));

        System.out.println("Secret Key exists: " +
                (System.getenv("MAILJET_SECRET_KEY") != null));
        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addRegisterView()
                .addRegisterUseCase()
                .build();

        application.setSize(1000, 1000);
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
