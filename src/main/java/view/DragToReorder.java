package view;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.SwingUtilities;
import java.awt.Cursor;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.BiConsumer;

/**
 * Lets the user drag a row of a list to a new position. The row moves through the
 * list while it is dragged, so the user sees the new order before letting go. When
 * the row is dropped somewhere new, the original and final positions are reported.
 *
 * @param <T> the type of the list's rows
 */
public final class DragToReorder<T> extends MouseAdapter {
  private final JList<T> list;
  private final DefaultListModel<T> model;
  private final BiConsumer<Integer, Integer> onDrop;
  private int fromIndex = -1;
  private int draggedIndex = -1;

  private DragToReorder(JList<T> list, DefaultListModel<T> model,
                        BiConsumer<Integer, Integer> onDrop) {
    this.list = list;
    this.model = model;
    this.onDrop = onDrop;
  }

  /**
   * Makes the rows of a list draggable.
   *
   * @param list   the list to drag rows in
   * @param model  the list's model, which is changed while a row is dragged
   * @param onDrop called with a row's original and new positions, starting at 0,
   *               when it is dropped somewhere new
   * @param <T>    the type of the list's rows
   * @return the installed drag handler
   */
  public static <T> DragToReorder<T> install(JList<T> list, DefaultListModel<T> model,
                                             BiConsumer<Integer, Integer> onDrop) {
    final DragToReorder<T> drag = new DragToReorder<>(list, model, onDrop);
    list.addMouseListener(drag);
    list.addMouseMotionListener(drag);
    return drag;
  }

  /**
   * Returns the position of the row being dragged.
   *
   * @return the dragged row's current position, or -1 when nothing is being dragged
   */
  public int getDraggedIndex() { return draggedIndex; }

  @Override
  public void mousePressed(MouseEvent e) {
    if (!list.isEnabled() || !SwingUtilities.isLeftMouseButton(e)) {
      return;
    }
    final int index = rowAt(e.getPoint());
    final Rectangle bounds = index < 0 ? null : list.getCellBounds(index, index);
    if (bounds != null && bounds.contains(e.getPoint())) {
      fromIndex = index;
    }
  }

  @Override
  public void mouseDragged(MouseEvent e) {
    if (fromIndex < 0) {
      return;
    }
    if (draggedIndex < 0) {
      draggedIndex = fromIndex;
      list.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
    }
    final int target = rowAt(e.getPoint());
    if (target >= 0 && target != draggedIndex) {
      model.add(target, model.remove(draggedIndex));
      draggedIndex = target;
      list.setSelectedIndex(target);
      list.ensureIndexIsVisible(target);
    }
    list.repaint();
  }

  @Override
  public void mouseReleased(MouseEvent e) {
    final int from = fromIndex;
    final int to = draggedIndex;
    fromIndex = -1;
    draggedIndex = -1;
    list.setCursor(Cursor.getDefaultCursor());
    list.repaint();
    if (from >= 0 && to >= 0 && to != from) {
      onDrop.accept(from, to);
    }
  }

  /** Returns the row nearest to a point in the list, or -1 if the list is empty. */
  private int rowAt(Point point) {
    return list.locationToIndex(point);
  }
}
