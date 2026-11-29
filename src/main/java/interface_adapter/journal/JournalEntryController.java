package interface_adapter.journal;

import entity.JournalEntry;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;
import use_case.journal.JournalEntryInputBoundary;
import use_case.journal.SpellingSuggestion;

/** Converts between the journal editor's images and the use case's data. */
public final class JournalEntryController {
  private final JournalEntryInputBoundary journal;

  public JournalEntryController(JournalEntryInputBoundary journal) {
    this.journal = journal;
  }

  public JournalEntryForm load(String questId) throws IOException {
    JournalEntry entry = journal.load(questId);
    byte[] photoBytes = entry.getPhoto();
    BufferedImage photo = null;
    if (photoBytes != null) {
      photo = ImageIO.read(new ByteArrayInputStream(photoBytes));
      if (photo == null) {
        throw new IOException("The saved photo could not be read.");
      }
    }
    return new JournalEntryForm(entry.getEntry(), photo);
  }

  public void save(String questId, JournalEntryForm form) throws IOException {
    byte[] photoBytes = null;
    if (form.photo != null) {
      ByteArrayOutputStream output = new ByteArrayOutputStream();
      if (!ImageIO.write(form.photo, "png", output)) {
        throw new IOException("The photo could not be encoded.");
      }
      photoBytes = output.toByteArray();
    }
    journal.save(questId, form.entry, photoBytes);
  }

  public List<SpellingSuggestion> checkSpelling(String reflection) throws IOException {
    return journal.checkSpelling(reflection);
  }
}
