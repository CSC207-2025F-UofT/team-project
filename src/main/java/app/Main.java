package app;

import java.awt.Dimension;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import data_access.SchemaInitializer;
import data_access.SqliteConnectionProvider;
import data_access.SqliteGameDataAccessObject;
import view.Theme;

/** Starts the game. All wiring lives in AppBuilder. */
public class Main {

    public static void main(String[] args) {
        SqliteConnectionProvider connections = new SqliteConnectionProvider();
        try {
            new SchemaInitializer(connections).initialize();
        } catch (SQLException ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, "Could not initialize the game database", ex);
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Couldn't open the local game database.", "UofTears", JOptionPane.ERROR_MESSAGE));
            return;
        }
        SqliteGameDataAccessObject saves = new SqliteGameDataAccessObject(connections);
        SwingUtilities.invokeLater(() -> {
            // The look has to be set before any screen is built.
            Theme.install();
            JFrame application = new AppBuilder(connections)
                    .addGameView()
                    .addDialogueView()
                    .addResultView()
                    .addNewGameUseCase()
                    .addIntroUseCase()
                    .addLoginView()
                    .addSignupView()
                    .addLoginUseCase()
                    .addSignupUseCase()
                    .addLogoutUseCase()
                    .addPersistenceUseCases(saves)
                    .addTranscriptUseCase(saves)
                    .addNavigateUseCase()
                    .addDonNoteUseCase()
                    .addStudySpotUseCase()
                    .addItemUseCase()
                    .addTalkToNpcUseCase()
                    .addMidtermUseCase()
                    .addEndDayUseCase()
                    .addQuitGameUseCase()
                    .build();
            application.setSize(920, 660);
            application.setMinimumSize(new Dimension(820, 600));
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
