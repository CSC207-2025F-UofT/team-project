package data_access;

import java.io.IOException;

/** Encodes fields for the project's single-line CSV records. */
final class CsvFormat {
    private CsvFormat() {
    }

    static String escape(Object value) throws IOException {
        String text = value == null ? "" : value.toString();
        if (text.contains("\n") || text.contains("\r")) {
            throw new IOException("Project text fields cannot contain line breaks.");
        }
        if (text.contains(",") || text.contains("\"")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}
