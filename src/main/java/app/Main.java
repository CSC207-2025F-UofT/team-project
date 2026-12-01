package app;

import data_access.SqliteAnnotationDAO;
import database.DatabaseManager;
import interface_adapter.add_annotation.AddAnnotationController;
import interface_adapter.add_annotation.AddAnnotationPresenter;
import interface_adapter.add_annotation.AddAnnotationViewModel;
import use_case.add_annotation.AddAnnotationInteractor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import view.SwingView;

/** Composition root: all concrete dependencies are wired here. */
public final class Main {
  /** Prepared statement index for the default document path. */
  private static final int DOCUMENT_ID_INDEX = 3;
  /** Prepared statement index for the default document page count. */
  private static final int PAGE_COUNT_INDEX = 4;

  private Main() { }

  /**
   * Starts the application and wires its dependencies.
   *
   * @param args command-line arguments
   */
  public static void main(final String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          try {
            Path databaseDirectory =
              Paths.get(System.getProperty("user.home"), ".pdfnotes");
            Files.createDirectories(databaseDirectory);
            DatabaseManager database =
              new DatabaseManager(
                databaseDirectory.resolve("app.db").toString());
            database.initSchema();
            ensureDefaultDocument(database);
            SqliteAnnotationDAO dataAccess =
              new SqliteAnnotationDAO(database);
            AddAnnotationViewModel viewModel = new AddAnnotationViewModel();
            AddAnnotationPresenter presenter = new AddAnnotationPresenter(viewModel);
            AddAnnotationController controller =
              new AddAnnotationController(
                new AddAnnotationInteractor(dataAccess, presenter));
            new SwingView(controller, viewModel).setVisible(true);
          } catch (Exception exception) {
            JOptionPane.showMessageDialog(
                null,
                "Could not initialise SQLite: " + exception.getMessage(),
                "Startup error",
                JOptionPane.ERROR_MESSAGE);
          }
        });
  }

  private static void ensureDefaultDocument(final DatabaseManager database) {
    String sql =
      "INSERT OR IGNORE INTO documents "
        + "(id, title, pdf_path, page_count) VALUES (?,?,?,?)";
    try (Connection connection = database.connect();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, "unsaved-document");
      statement.setString(2, "Unsaved Document");
      statement.setString(DOCUMENT_ID_INDEX, "");
      statement.setInt(PAGE_COUNT_INDEX, 1);
      statement.executeUpdate();
    } catch (Exception exception) {
      throw new RuntimeException(
          "Could not initialise default document", exception);
    }
  }
}

