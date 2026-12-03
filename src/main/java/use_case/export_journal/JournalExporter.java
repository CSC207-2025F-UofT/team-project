package use_case.export_journal;

import entity.JournalEntry;

import java.io.IOException;
import java.util.List;

/**
 * Writes a trip's journal to a file in some format. The interactor only depends on this interface, so a new
 * format (such as PDF) can be added as another implementation without changing the use case.
 */
public interface JournalExporter {

    /**
     * Returns whether exporting to a path would replace an existing file.
     * @param destinationPath the file to check
     * @return true if the file already exists
     */
    boolean exists(String destinationPath);

    /**
     * Writes the entries to a file, replacing it if it exists. Photos whose files are missing are left out
     * instead of stopping the export.
     * @param tripId the trip the entries belong to
     * @param entries the entries to write, in the order they should appear
     * @param destinationPath the file to write
     * @return how many photos were left out because their file was missing
     * @throws IOException if the file or its photos cannot be written
     */
    int export(String tripId, List<JournalEntry> entries, String destinationPath) throws IOException;
}
