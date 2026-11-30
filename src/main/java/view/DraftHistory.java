package view;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.text.JTextComponent;
import javax.swing.event.DocumentEvent;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.undo.CompoundEdit;
import javax.swing.undo.UndoManager;
import javax.swing.undo.UndoableEdit;

/** Tracks word-sized typing steps across both fields of the open form. */
final class DraftHistory extends HistoryControls {
  private final UndoManager edits = new UndoManager();
  private CompoundEdit word;
  private Document document;
  private int nextOffset;
  private boolean afterWhitespace;

  DraftHistory(JTextComponent... fields) {
    for (JTextComponent field : fields) {
      field.getDocument().addUndoableEditListener(event -> record(event.getEdit()));
      field.addFocusListener(new FocusAdapter() {
        @Override public void focusLost(FocusEvent event) { finishWord(); }
      });
      bindFocusedField(field);
    }
    undo.addActionListener(e -> { finishWord(); edits.undo(); refresh(); });
    redo.addActionListener(e -> { edits.redo(); refresh(); });
    refresh();
  }

  private void record(UndoableEdit edit) {
    if (edit instanceof DocumentEvent) {
      DocumentEvent change = (DocumentEvent) edit;
      if (change.getType() == DocumentEvent.EventType.INSERT && change.getLength() == 1) {
        recordCharacter(edit, change);
        refresh();
        return;
      }
    }
    // Keep pastes, cuts and deletions as individual editing operations.
    finishWord();
    edits.addEdit(edit);
    refresh();
  }

  private void recordCharacter(UndoableEdit edit, DocumentEvent change) {
    int offset = change.getOffset();
    Document source = change.getDocument();
    boolean whitespace;
    try {
      whitespace = Character.isWhitespace(source.getText(offset, 1).charAt(0));
    }
    catch (BadLocationException ex) {
      throw new IllegalStateException("Invalid insertion offset", ex);
    }
    if (source != document || offset != nextOffset || (afterWhitespace && !whitespace)) {
      finishWord();
    }
    if (word == null) { word = new CompoundEdit(); }
    word.addEdit(edit);
    document = source;
    nextOffset = offset + 1;
    afterWhitespace = whitespace;
  }

  private void finishWord() {
    if (word != null) {
      word.end();
      edits.addEdit(word);
      word = null;
      document = null;
    }
  }

  void reset() {
    finishWord();
    edits.discardAllEdits();
    refresh();
  }

  public void refresh() {
    undo.setEnabled(isEnabled() && (word != null || edits.canUndo()));
    redo.setEnabled(isEnabled() && word == null && edits.canRedo());
  }
}
