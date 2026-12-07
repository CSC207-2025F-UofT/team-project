package interface_adapter.resume;

import java.util.ArrayList;
import java.util.List;

/** Small text helpers shared by the resume draft classes. */
final class ResumeText {

  private ResumeText() {
  }

  /** Returns the text with surrounding whitespace removed, treating null as empty. */
  static String clean(String text) {
    return text == null ? "" : text.trim();
  }

  /** Splits text on the given separator pattern, dropping blank pieces and list markers. */
  static List<String> items(String text, String separatorPattern) {
    List<String> items = new ArrayList<>();
    for (String piece : clean(text).split(separatorPattern)) {
      String item = piece.trim().replaceFirst("^[-*•]+\\s*", "").trim();
      if (!item.isEmpty()) {
        items.add(item);
      }
    }
    return items;
  }
}
