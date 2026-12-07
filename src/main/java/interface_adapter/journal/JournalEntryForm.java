package interface_adapter.journal;

import java.awt.image.BufferedImage;

/** Data exchanged with the journal editor. */
public final class JournalEntryForm {
  public final String entry;
  public final BufferedImage photo;

  /** Creates the form contents shown in the journal entry view. */
  public JournalEntryForm(String entry, BufferedImage photo) {
    this.entry = entry;
    this.photo = photo;
  }
}
