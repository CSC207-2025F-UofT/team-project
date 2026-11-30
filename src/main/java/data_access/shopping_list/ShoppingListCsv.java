package data_access.shopping_list;

import java.io.IOException;
import java.io.PushbackReader;
import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

/** CSV quoting and parsing used by shopping-list storage. */
final class ShoppingListCsv {
    private ShoppingListCsv() {
    }

    static List<List<String>> read(Reader source) throws IOException {
        PushbackReader reader = new PushbackReader(source, 1);
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean closedQuote = false;
        int value;

        while ((value = reader.read()) != -1) {
            char current = (char) value;

            if (quoted) {
                if (current == '"') {
                    int next = reader.read();
                    if (next == '"') {
                        field.append('"');
                    } else {
                        quoted = false;
                        closedQuote = true;
                        if (next != -1) {
                            reader.unread(next);
                        }
                    }
                } else {
                    field.append(current);
                }
            } else if (current == ',' || current == '\n' || current == '\r') {
                row.add(field.toString());
                field.setLength(0);
                closedQuote = false;

                if (current != ',') {
                    rows.add(row);
                    row = new ArrayList<>();
                    if (current == '\r') {
                        int next = reader.read();
                        if (next != '\n' && next != -1) {
                            reader.unread(next);
                        }
                    }
                }
            } else if (current == '"' && field.length() == 0 && !closedQuote) {
                quoted = true;
            } else {
                if (closedQuote || current == '"') {
                    throw new IOException("Invalid CSV quoting.");
                }
                field.append(current);
            }
        }

        if (quoted) {
            throw new IOException("Unclosed quoted CSV field.");
        }

        if (!row.isEmpty() || field.length() > 0 || closedQuote) {
            row.add(field.toString());
            rows.add(row);
        }

        return rows;
    }

    static void writeRow(Writer writer, List<String> fields) throws IOException {
        for (int index = 0; index < fields.size(); index++) {
            if (index > 0) {
                writer.write(',');
            }
            writer.write('"');
            writer.write(fields.get(index).replace("\"", "\"\""));
            writer.write('"');
        }
        writer.write('\n');
    }
}
