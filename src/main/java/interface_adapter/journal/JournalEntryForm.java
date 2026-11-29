package interface_adapter.journal;

import java.awt.image.BufferedImage;

/** Data exchanged with the journal editor. */
public final class JournalEntryForm {
    public final String entry;
    public final BufferedImage photo;

    public JournalEntryForm(String entry, BufferedImage photo) {
        this.entry = entry;
        this.photo = photo;
    }
}
