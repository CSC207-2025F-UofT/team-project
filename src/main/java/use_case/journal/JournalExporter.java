package use_case.journal;

import entity.JournalEntry;
import entity.Trip;

import java.io.IOException;
import java.util.List;

/**
 * Writes a trip's journal to a file. HTML is the only format for now; another format
 * (such as PDF) can be added as another implementation without changing the use case.
 */
public interface JournalExporter {

    // Writes the entries, in the order given, to the file, replacing it if it exists.
    void export(Trip trip, List<JournalEntry> entries, String destinationPath) throws IOException;
}
