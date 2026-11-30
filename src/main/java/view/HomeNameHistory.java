package view;

import entity.EditTimeline;
import entity.MementoHistory;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Records word-sized name drafts on the same timeline as committed home-page edits. */
final class HomeNameHistory implements EditTimeline, DocumentListener {
  private final JTextField field;
  private final Runnable refresh;
  private MementoHistory<String> history = new MementoHistory<>();
  private String previous = "";
  private int nextOffset = -1;
  private boolean applying;

  HomeNameHistory(JTextField field, Runnable refresh) {
    this.field = field;
    this.refresh = refresh;
    field.getDocument().addDocumentListener(this);
    field.addFocusListener(new java.awt.event.FocusAdapter() {
      @Override public void focusLost(java.awt.event.FocusEvent event) { nextOffset = -1; }
    });
  }

  public long undoOrder() { return history.undoOrder(); }
  public long redoOrder() { return history.redoOrder(); }
  public long lastEdit() { return history.lastEdit(); }
  public void undo() { apply(history.undo(previous)); }
  public void redo() { apply(history.redo(previous)); }

  void reset() {
    history = new MementoHistory<>();
    apply("");
  }

  private void apply(String value) {
    applying = true;
    try { field.setText(value); }
    finally { applying = false; }
    previous = value;
    nextOffset = -1;
    refresh.run();
  }

  public void insertUpdate(DocumentEvent event) { changed(event, true); }
  public void removeUpdate(DocumentEvent event) { changed(event, false); }
  public void changedUpdate(DocumentEvent event) { }

  private void changed(DocumentEvent event, boolean insert) {
    if (applying) { return; }
    String current = field.getText();
    int offset = event.getOffset();
    boolean typed = insert && event.getLength() == 1;
    if (!typed || offset != nextOffset || offset == 0
        || (Character.isWhitespace(previous.charAt(offset - 1))
            && !Character.isWhitespace(current.charAt(offset)))) {
      history.record(previous);
    }
    nextOffset = typed ? offset + 1 : -1;
    previous = current;
    refresh.run();
  }
}
