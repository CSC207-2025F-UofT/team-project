package app;

import javax.swing.*;
import view.FontManager;

/**
 * The Main class that builds the application.
 */
public class Main {
  /**
   * Builds the application using AppBuilder.
   *
   * @param args command-line arguments passed to the application
   */
  public static void main(String[] args) {
    FontManager.loadFonts();

    AppBuilder appBuilder = new AppBuilder();
    JFrame application = appBuilder
        .addTimerSettingsView()
        .addHomeView()
        .addFSView()
        .addGameView()
        .addNavigationBar()
        .addUpdateTimerSettingsUseCase()
        .addOpenSettingsUseCase()
        .addStartTimerUseCase()
        .addCancelTimerUseCase()
        .addSwitchViewUseCase()
        .addFlashcardGenerator()
        .addFSUseCase()
        .addFlashcardGeneratorUseCase()
        .addGameUseCase()
        .addInspirationalQuoteUseCase()
        .build();

    application.setLocationRelativeTo(null);
    application.setVisible(true);
  }
}
