package view;

import data_access.SqliteAnnotationDAO;
import database.DatabaseManager;
import interface_adapter.add_annotation.AddAnnotationController;
import interface_adapter.add_annotation.AddAnnotationPresenter;
import interface_adapter.add_annotation.AddAnnotationViewModel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import use_case.add_annotation.AddAnnotationInteractor;

/**
 * Preview entry point that wires the real SQLite-backed annotation use case into
 * {@link MainFrame}, so click-to-place annotations are genuinely persisted. The
 * production composition root remains {@code app.Main}; this temporary demo can be
 * removed once the single-window integration is moved there.
 */
public final class WireframeDemo {
  /** Default document that annotations are attached to before PDF import exists. */
  private static final String DEFAULT_DOCUMENT_ID = "unsaved-document";
  /** Column index for the document path in the insert statement. */
  private static final int PATH_COLUMN = 3;
  /** Column index for the page count in the insert statement. */
  private static final int PAGE_COUNT_COLUMN = 4;

  private WireframeDemo() {}

  /**
   * Bootstraps the database and launches the wired window.
   *
   * @param args command-line arguments (unused)
   */
  public static void main(final String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          try {
            final Path databaseDirectory =
                Paths.get(System.getProperty("user.home"), ".pdfnotes");
            Files.createDirectories(databaseDirectory);
            final DatabaseManager database =
                new DatabaseManager(databaseDirectory.resolve("app.db").toString());
            database.initSchema();
            ensureDefaultDocument(database);

            final SqliteAnnotationDAO dataAccess = new SqliteAnnotationDAO(database);
            final AddAnnotationViewModel viewModel = new AddAnnotationViewModel();
            final AddAnnotationPresenter presenter = new AddAnnotationPresenter(viewModel);
            final AddAnnotationController controller =
                new AddAnnotationController(new AddAnnotationInteractor(dataAccess, presenter));

            new MainFrame(controller, viewModel, DEFAULT_DOCUMENT_ID).setVisible(true);
          } catch (Exception exception) {
            JOptionPane.showMessageDialog(
                null,
                "Could not start the wireframe: " + exception.getMessage(),
                "Startup error",
                JOptionPane.ERROR_MESSAGE);
          }
        });
  }

  private static void ensureDefaultDocument(final DatabaseManager database) {
    final String sql =
        "INSERT OR IGNORE INTO documents "
            + "(id, title, pdf_path, page_count) VALUES (?,?,?,?)";
    try (Connection connection = database.connect();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, DEFAULT_DOCUMENT_ID);
      statement.setString(2, "Unsaved Document");
      statement.setString(PATH_COLUMN, "");
      statement.setInt(PAGE_COUNT_COLUMN, 1);
      statement.executeUpdate();
    } catch (Exception exception) {
      throw new RuntimeException("Could not initialise default document", exception);
    }
  }
}
