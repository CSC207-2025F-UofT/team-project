package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::showApplication);
    }

    private static void showApplication() {
        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addLoginView()
                .addSignupView()
                .addLoggedInView()
                .addRecordTransactionView()
                .addViewBudgetProgressView()
                .addTransactionHistoryView()
                .addGambleView()
                .addSetBudgetView()
                .addSignupUseCase()
                .addLoginUseCase()
                .addChangePasswordUseCase()
                .addLogoutUseCase()
                .addGoogleLoginUseCase()
                .addRecordTransactionUseCase()
                .addViewBudgetProgressUseCase()
                .addTransactionHistoryUseCase()
                .addGambleUseCase()
                .addSetBudgetUseCase()
                .addAdoptPetView()
                .addInteractWithPetView()
                .addFrisbeeGameView()
                .addInteractWithPetUseCase()
                .addGetPetPictureUseCase()
                .addAdoptPetUseCase()
                .addPlayWithPetUseCase()
                .addPetShopView()
                .addPurchasePetItemUseCase()
                .addOpenPetShopUseCase()
                .addUsePetItemUseCase()
                .addPlayWithPetUseCase()
                .addChatWithPetUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
