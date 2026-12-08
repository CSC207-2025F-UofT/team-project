package data_access;

import database.DatabaseManager;
import entity.Annotation;
import entity.AnnotationPosition;
import entity.TextRange;
import use_case.add_annotation.AddAnnotationDataAccessInterface;
import use_case.delete_annotation.DeleteAnnotationDataAccessInterface;
import use_case.highlight_text.HighlightTextDataAccessInterface;
import use_case.load_annotations.LoadAnnotationsDataAccessInterface;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Data access object for the SQLite database. */
public final class SqliteAnnotationDAO
  implements
      AddAnnotationDataAccessInterface,
      DeleteAnnotationDataAccessInterface,
      HighlightTextDataAccessInterface,
      LoadAnnotationsDataAccessInterface {
  /** Prepared statement index for the annotation ID. */
  private static final int ID_COLUMN = 1;
  /** Prepared statement index for the document ID. */
  private static final int DOCUMENT_ID_COLUMN = 2;
  /** Prepared statement index for the page number. */
  private static final int PAGE_COLUMN = 3;
  /** Prepared statement index for the x-coordinate. */
  private static final int X_COLUMN = 4;
  /** Prepared statement index for the y-coordinate. */
  private static final int Y_COLUMN = 5;
  /** Prepared statement index for the annotation width. */
  private static final int WIDTH_COLUMN = 6;
  /** Prepared statement index for the annotation height. */
  private static final int HEIGHT_COLUMN = 7;
  /** Prepared statement index for the LaTeX content. */
  private static final int LATEX_COLUMN = 8;
  /** Prepared statement index for the annotation kind. */
  private static final int KIND_COLUMN = 9;
  /** Prepared statement index for the referenced annotation. */
  private static final int REFERS_TO_COLUMN = 10;
  /** Prepared statement index for the first highlighted glyph. */
  private static final int START_GLYPH_COLUMN = 11;
  /** Prepared statement index for the last highlighted glyph. */
  private static final int END_GLYPH_COLUMN = 12;

  /** Database manager used by this adapter. */
  private final DatabaseManager databaseManager;

  /**
  * Creates an annotation data access object backed by a database manager.
   *
  * @param manager the database manager
   */
  public SqliteAnnotationDAO(final DatabaseManager manager) {
    this.databaseManager = manager;
  }

  @Override
  public void save(final Annotation annotation) {
    String sql =
        "INSERT INTO annotations "
          + "(id, document_id, page, x, y, width, height, latex, kind, "
          + "refers_to, start_glyph, end_glyph) "
            + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
    try (Connection connection = databaseManager.connect();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(ID_COLUMN, annotation.getId());
      statement.setString(DOCUMENT_ID_COLUMN, annotation.getDocumentId());
      statement.setInt(PAGE_COLUMN, annotation.getPage());
      setNullableDouble(statement, X_COLUMN, annotation.getX());
      setNullableDouble(statement, Y_COLUMN, annotation.getY());
      setNullableDouble(statement, WIDTH_COLUMN, annotation.getWidth());
      setNullableDouble(statement, HEIGHT_COLUMN, annotation.getHeight());
      statement.setString(LATEX_COLUMN, annotation.getLatex());
      statement.setString(KIND_COLUMN, annotation.getKind());
      statement.setString(REFERS_TO_COLUMN, annotation.getRefersTo());
      final TextRange range = annotation.getTextRange();
      setNullableInteger(statement, START_GLYPH_COLUMN, range == null ? null : range.getStart());
      setNullableInteger(statement, END_GLYPH_COLUMN, range == null ? null : range.getEnd());
      statement.executeUpdate();
    } catch (SQLException exception) {
        throw new RuntimeException(
          "Failed to save annotation", exception);
    }
  }

  @Override
  public void deleteById(final String annotationId) {
    try (Connection connection = databaseManager.connect()) {
      try (PreparedStatement references =
          connection.prepareStatement(
              "UPDATE annotations SET refers_to = NULL WHERE refers_to = ?")) {
        references.setString(1, annotationId);
        references.executeUpdate();
      }
      try (PreparedStatement statement =
          connection.prepareStatement("DELETE FROM annotations WHERE id = ?")) {
        statement.setString(1, annotationId);
        statement.executeUpdate();
      }
    } catch (SQLException exception) {
      throw new RuntimeException("Failed to delete annotation", exception);
    }
  }

  /**
   * Finds annotations for a document on a specific page.
   *
   * @param documentId the document identifier
   * @param page the page number
   * @return the matching annotations
   */
  public List<Annotation> findByDocumentAndPage(
      final String documentId, final int page) {
    return findAnnotations(
        "SELECT * FROM annotations WHERE document_id = ? AND page = ?",
        documentId,
        page);
  }

  @Override
  public List<Annotation> findByDocument(final String documentId) {
    return findAnnotations(
        "SELECT * FROM annotations WHERE document_id = ? ORDER BY page, rowid",
        documentId,
        null);
  }

  private List<Annotation> findAnnotations(
      final String sql, final String documentId, final Integer page) {
    List<Annotation> annotations = new ArrayList<>();
    try (Connection connection = databaseManager.connect();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, documentId);
      if (page != null) {
        statement.setInt(2, page);
      }
      try (ResultSet rows = statement.executeQuery()) {
        while (rows.next()) {
          annotations.add(
              new Annotation(
                  rows.getString("id"),
                  rows.getString("document_id"),
                  rows.getInt("page"),
                  new AnnotationPosition(
                      getNullableDouble(rows, "x"),
                      getNullableDouble(rows, "y"),
                      getNullableDouble(rows, "width"),
                      getNullableDouble(rows, "height")),
                  rows.getString("latex"),
                  rows.getString("kind"),
                  rows.getString("refers_to"),
                  getNullableTextRange(rows)));
        }
      }
    } catch (SQLException exception) {
      throw new RuntimeException("Failed to load annotations", exception);
    }
    return annotations;
  }

  private static void setNullableDouble(
      final PreparedStatement statement, final int index, final Double value)
      throws SQLException {
    if (value == null) {
      statement.setNull(index, java.sql.Types.REAL);
    } else {
      statement.setDouble(index, value);
    }
  }

  private static void setNullableInteger(
      final PreparedStatement statement, final int index, final Integer value)
      throws SQLException {
    if (value == null) {
      statement.setNull(index, java.sql.Types.INTEGER);
    } else {
      statement.setInt(index, value);
    }
  }

  /** Reads the highlighted glyph range, or null for a row that is not a highlight. */
  private static TextRange getNullableTextRange(final ResultSet rows) throws SQLException {
    final int start = rows.getInt("start_glyph");
    if (rows.wasNull()) {
      return null;
    }
    final int end = rows.getInt("end_glyph");
    return rows.wasNull() ? null : new TextRange(start, end);
  }

  private static Double getNullableDouble(
      final ResultSet rows, final String column) throws SQLException {
    double value = rows.getDouble(column);
    return rows.wasNull() ? null : value;
  }
}
