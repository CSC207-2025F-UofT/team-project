package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addSignupView()
                .addLoginView()
                .addEditorView()
                .addFormatTextUseCase()
                .addLoadFontsUseCase()
                .addCreationUseCase()
                .addSavingUseCase()
                .addOpeningUseCase()
                .addSignupUseCase()
                .addLoginUseCase()
                .addLogoutUseCase()
                .addCreateSharedDocumentUseCase()
                .addJoinSharedDocumentUseCase()
                .addSpellcheckUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}