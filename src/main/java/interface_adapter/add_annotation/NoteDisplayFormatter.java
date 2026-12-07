package interface_adapter.add_annotation;

import java.util.ArrayList;
import java.util.List;
import use_case.add_annotation.NoteContentParser;
import use_case.add_annotation.NoteSegment;

/**
 * Turns note content into a {@link NoteDisplay} for the view, using the same rules the
 * add-annotation use case uses to accept a note. The view uses it for the live preview
 * while the user types and to draw saved notes on the page.
 */
public final class NoteDisplayFormatter {

  private NoteDisplayFormatter() { }

  /**
   * Formats note content for display. A note that is not well formed is shown as plain
   * text together with the problem, so the user can see and fix it.
   *
   * @param content the note as the user typed it
   * @return the note ready to draw
   */
  public static NoteDisplay format(final String content) {
    final String note = content == null ? "" : content;
    try {
      final List<NoteDisplay.Part> parts = new ArrayList<>();
      for (NoteSegment segment : NoteContentParser.parse(note)) {
        parts.add(new NoteDisplay.Part(kindOf(segment.getKind()), segment.getText()));
      }
      return new NoteDisplay(parts, null);
    } catch (IllegalArgumentException exception) {
      return new NoteDisplay(
          List.of(new NoteDisplay.Part(NoteDisplay.PartKind.TEXT, note)),
          exception.getMessage());
    }
  }

  private static NoteDisplay.PartKind kindOf(final NoteSegment.Kind kind) {
    switch (kind) {
      case INLINE_MATH:
        return NoteDisplay.PartKind.INLINE_MATH;
      case DISPLAY_MATH:
        return NoteDisplay.PartKind.DISPLAY_MATH;
      default:
        return NoteDisplay.PartKind.TEXT;
    }
  }
}
