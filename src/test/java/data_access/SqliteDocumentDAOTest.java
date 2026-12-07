package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import database.DatabaseManager;
import entity.PdfDocument;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SqliteDocumentDAOTest {
  @TempDir Path tempDir;

  private DatabaseManager database;
  private SqliteDocumentDAO dao;

  @BeforeEach
  void setUp() {
    database = new DatabaseManager(tempDir.resolve("documents.db").toString());
    database.initSchema();
    dao = new SqliteDocumentDAO(database);
  }

  @Test
  void savesAndFindsByPathAndId() {
    dao.save(new PdfDocument("doc-1", "Lecture 1", "/notes/lecture1.pdf", 14));

    final PdfDocument byPath = dao.findByPath("/notes/lecture1.pdf");
    assertEquals("doc-1", byPath.getId());
    assertEquals("Lecture 1", byPath.getTitle());
    assertEquals(14, byPath.getPageCount());
    assertEquals("/notes/lecture1.pdf", dao.findById("doc-1").getFilePath());
  }

  @Test
  void savingSameIdUpdatesInsteadOfFailing() {
    dao.save(new PdfDocument("doc-1", "Draft", "/p.pdf", 3));
    dao.save(new PdfDocument("doc-1", "Draft", "/p.pdf", 5));

    assertEquals(5, dao.findById("doc-1").getPageCount());
  }

  @Test
  void unknownPathOrIdGivesNull() {
    assertNull(dao.findByPath("/missing.pdf"));
    assertNull(dao.findById("missing"));
  }

  @Test
  void findsDocumentsSavedAcrossConnectionsInRecentFirstOrder() {
    dao.save(new PdfDocument("doc-1", "First", "/first.pdf", 2));
    dao.save(new PdfDocument("doc-2", "Second", "/second.pdf", 4));

    final java.util.List<PdfDocument> documents = dao.findAll();

    assertEquals(2, documents.size());
    assertEquals("doc-2", documents.get(0).getId());
    assertEquals("doc-1", documents.get(1).getId());
  }

  @Test
  void skipsSavedRowsWithBlankRequiredFields() throws SQLException {
    try (Connection connection = database.connect();
        PreparedStatement statement =
            connection.prepareStatement(
                "INSERT INTO documents (id, title, pdf_path, page_count) VALUES (?, ?, ?, ?)")) {
      statement.setString(1, "legacy-doc");
      statement.setString(2, "Legacy document");
      statement.setString(3, " ");
      statement.setInt(4, 3);
      statement.executeUpdate();
    }

    assertEquals(0, dao.findAll().size());
  }
}
