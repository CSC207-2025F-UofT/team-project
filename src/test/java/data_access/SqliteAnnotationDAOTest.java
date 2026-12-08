package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import database.DatabaseManager;
import entity.Annotation;
import entity.AnnotationPosition;
import entity.TextRange;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SqliteAnnotationDAOTest {
  @TempDir Path tempDir;

  private DatabaseManager databaseManager;
  private SqliteAnnotationDAO dao;

  @BeforeEach
  void setUp() throws SQLException {
    databaseManager = new DatabaseManager(tempDir.resolve("annotations.db").toString());
    databaseManager.initSchema();
    dao = new SqliteAnnotationDAO(databaseManager);

    try (Connection connection = databaseManager.connect();
        PreparedStatement statement =
            connection.prepareStatement(
                "INSERT INTO documents (id, title, pdf_path, page_count) VALUES (?, ?, ?, ?)")) {
      statement.setString(1, "document-1");
      statement.setString(2, "Test document");
      statement.setString(3, "test.pdf");
      statement.setInt(4, 3);
      statement.executeUpdate();
    }
  }

  @Test
  void savesAndFindsAnnotationWithNullableCoordinates() {
    final Annotation annotation =
        new Annotation(
            "annotation-1",
            "document-1",
            2,
            new AnnotationPosition(null, 3.5, null, 4.5),
            "x^2",
            "manual",
            null);
    dao.save(annotation);

    final List<Annotation> found = dao.findByDocumentAndPage("document-1", 2);

    assertEquals(1, found.size());
    final Annotation loaded = found.get(0);
    assertEquals("annotation-1", loaded.getId());
    assertEquals("document-1", loaded.getDocumentId());
    assertEquals(2, loaded.getPage());
    assertNull(loaded.getX());
    assertEquals(3.5, loaded.getY());
    assertNull(loaded.getWidth());
    assertEquals(4.5, loaded.getHeight());
    assertEquals("x^2", loaded.getLatex());
    assertEquals("manual", loaded.getKind());
    assertNull(loaded.getRefersTo());
    assertEquals(0, dao.findByDocumentAndPage("document-1", 1).size());
    assertEquals(0, dao.findByDocumentAndPage("another-document", 2).size());
  }

  @Test
  void rejectsAnnotationForMissingDocument() {
    final Annotation annotation =
        new Annotation(
            "annotation-1",
            "missing-document",
            1,
            new AnnotationPosition(0.0, 0.0, 1.0, 1.0),
            "x",
            "manual",
            null);

    final RuntimeException exception =
        assertThrows(RuntimeException.class, () -> dao.save(annotation));

    assertEquals("Failed to save annotation", exception.getMessage());
  }

  @Test
  void findsSavedAnnotationsAcrossAllPagesAfterDaoIsReopened() {
    dao.save(
        new Annotation(
            "annotation-page-1",
            "document-1",
            1,
            new AnnotationPosition(0.2, 0.3, null, null),
            "first note",
            "manual",
            null));
    dao.save(
        new Annotation(
            "annotation-page-3",
            "document-1",
            3,
            new AnnotationPosition(0.6, 0.7, null, null),
            "later note",
            "manual",
            null));

    final List<Annotation> reloaded =
        new SqliteAnnotationDAO(databaseManager).findByDocument("document-1");

    assertEquals(2, reloaded.size());
    assertEquals("annotation-page-1", reloaded.get(0).getId());
    assertEquals(1, reloaded.get(0).getPage());
    assertEquals("first note", reloaded.get(0).getLatex());
    assertEquals("annotation-page-3", reloaded.get(1).getId());
    assertEquals(3, reloaded.get(1).getPage());
    assertEquals(0, dao.findByDocument("another-document").size());
  }

  @Test
  void deletesAnnotationAndClearsReferencesToIt() {
    dao.save(
        new Annotation(
            "annotation-1",
            "document-1",
            1,
            new AnnotationPosition(0.1, 0.2, null, null),
            "first",
            "manual",
            null));
    dao.save(
        new Annotation(
            "annotation-2",
            "document-1",
            1,
            new AnnotationPosition(0.3, 0.4, null, null),
            "second",
            "auto-reference",
            "annotation-1"));

    dao.deleteById("annotation-1");

    final List<Annotation> remaining = dao.findByDocumentAndPage("document-1", 1);
    assertEquals(1, remaining.size());
    assertEquals("annotation-2", remaining.get(0).getId());
    assertNull(remaining.get(0).getRefersTo());
  }

  @Test
  void savesAndFindsHighlightWithItsGlyphRange() {
    dao.save(
        new Annotation(
            "highlight-1",
            "document-1",
            2,
            new AnnotationPosition(0.1, 0.2, 0.5, 0.03),
            "Let G be a group.",
            "highlight",
            null,
            new TextRange(12, 28)));
    dao.save(
        new Annotation(
            "note-1",
            "document-1",
            2,
            new AnnotationPosition(0.4, 0.5, null, null),
            "a note",
            "manual",
            null));

    final List<Annotation> reloaded =
        new SqliteAnnotationDAO(databaseManager).findByDocument("document-1");

    assertEquals(2, reloaded.size());
    final Annotation highlight = reloaded.get(0);
    assertEquals("highlight", highlight.getKind());
    assertEquals("Let G be a group.", highlight.getLatex());
    assertEquals(new TextRange(12, 28), highlight.getTextRange());
    assertEquals(0.5, highlight.getWidth());
    assertNull(reloaded.get(1).getTextRange());
  }

  @Test
  void addsGlyphRangeColumnsToDatabaseCreatedBeforeHighlights() throws SQLException {
    final DatabaseManager oldDatabase =
        new DatabaseManager(tempDir.resolve("old.db").toString());
    try (Connection connection = oldDatabase.connect();
        Statement statement = connection.createStatement()) {
      statement.execute(
          "CREATE TABLE documents (id TEXT PRIMARY KEY, title TEXT NOT NULL,"
              + " pdf_path TEXT NOT NULL, page_count INTEGER NOT NULL)");
      statement.execute(
          "CREATE TABLE annotations (id TEXT PRIMARY KEY,"
              + " document_id TEXT NOT NULL REFERENCES documents(id) ON DELETE CASCADE,"
              + " page INTEGER NOT NULL, x REAL, y REAL, width REAL, height REAL,"
              + " latex TEXT NOT NULL, kind TEXT NOT NULL,"
              + " refers_to TEXT REFERENCES annotations(id))");
      statement.execute("INSERT INTO documents VALUES ('document-1', 'Old', 'old.pdf', 1)");
      statement.execute(
          "INSERT INTO annotations (id, document_id, page, x, y, latex, kind)"
              + " VALUES ('old-note', 'document-1', 1, 0.5, 0.5, 'kept', 'manual')");
    }

    oldDatabase.initSchema();
    oldDatabase.initSchema();
    final SqliteAnnotationDAO oldDao = new SqliteAnnotationDAO(oldDatabase);
    oldDao.save(
        Annotation.highlight(
            "document-1",
            1,
            new AnnotationPosition(0.1, 0.1, 0.2, 0.02),
            "new",
            new TextRange(0, 2)));

    final List<Annotation> reloaded = oldDao.findByDocument("document-1");
    assertEquals(2, reloaded.size());
    assertEquals("kept", reloaded.get(0).getLatex());
    assertNull(reloaded.get(0).getTextRange());
    assertEquals(new TextRange(0, 2), reloaded.get(1).getTextRange());
  }
}
