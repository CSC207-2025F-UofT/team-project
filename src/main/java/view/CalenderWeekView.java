package view;

import interfaceadapters.ViewModel;
import interfaceadapters.editevents.CalenderState;
import interfaceadapters.editevents.Controller;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;

/**
 * The week calendar (use case 4): seven day columns with the time down the left side, and one box
 * per block.
 *
 * <p>Clicking a box asks the controller to view that block, then opens the event editor on it.
 */
public class CalenderWeekView extends JPanel implements PropertyChangeListener {

  private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
  private static final int HEADER_HEIGHT = 28;
  private static final int TIME_COLUMN_WIDTH = 52;
  private static final int DEFAULT_DAY_HOURS =
      12; // 09:00 to 21:00, the day that should fit a full screen window
  private static final int MIN_HOUR_HEIGHT =
      36; // never squash the hours smaller than this, scroll instead
  private static final int MAX_HOUR_HEIGHT = 80;
  private static final int FALLBACK_HOUR_HEIGHT = 48; // used before the window has a size
  private static final int TEXT_PADDING = 6; // space between a block's edge and its text
  private static final int BOTTOM_PADDING = 12; // room under the last hour line for its label

  private static final Color FIXED_COLOR = new Color(66, 133, 244); // events
  private static final Color FLEXIBLE_COLOR = new Color(52, 168, 83); // focus blocks
  private static final Color GRID_COLOR = new Color(220, 220, 220);

  private final ViewModel<CalenderState> viewModel;
  private final Controller controller;

  private List<CalenderState.BlockRow> blocks = List.of();
  private int dayStartMinute = 9 * 60; // the schedule's day start and end, set from the state
  private int dayEndMinute = 21 * 60;
  private String selectedId; // id of the block being edited, null if none

  private final JScrollPane scrollPane;
  private final Grid grid; // the drawn week, inside the scroll pane
  private final List<Consumer<Boolean>> editorOpenListeners = new ArrayList<>();
  private JDialog editorDialog; // the event editor window, built the first time it is needed
  private boolean
      openEditorOnNextState; // true only while a click is waiting for the presenter's answer

  /**
   * Builds the calendar and shows the current state.
   *
   * @param viewModel where the calendar's state comes from
   * @param controller where clicks on blocks are sent
   */
  public CalenderWeekView(ViewModel<CalenderState> viewModel, Controller controller) {
    this.viewModel = viewModel;
    this.controller = controller;

    viewModel.addPropertyChangeListener(
        this); // receives signal from ViewModel via firePropertyChange during setState function

    setLayout(new BorderLayout());
    grid = new Grid();
    scrollPane = new JScrollPane(grid);
    add(scrollPane, BorderLayout.CENTER); // the week scrolls when it is taller than the window
    // the hour height depends on the window, so lay the grid out again when the window changes size
    scrollPane
        .getViewport()
        .addComponentListener(
            new java.awt.event.ComponentAdapter() {
              @Override
              public void componentResized(java.awt.event.ComponentEvent e) {
                grid.revalidate();
                grid.repaint();
              }
            });

    // Clicking a block sends its id to the controller
    grid.addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent e) {
            CalenderState.BlockRow hit = grid.blockAt(e.getX(), e.getY());
            if (hit != null) {
              // The presenter answers right away through the view model. If the event is found,
              // showState sees this flag and opens the editor. If not, an error comes back and
              // nothing opens.
              openEditorOnNextState = true;
              controller.viewEvent(hit.getId());
              openEditorOnNextState = false;
            }
          }
        });

    showState(viewModel.getState());
  }

  // ViewModel -> screen
  // Called everytime presenter calls viewModel.setState()
  @Override
  public void propertyChange(PropertyChangeEvent event) {
    showState(viewModel.getState());
  }

  /**
   * Redraws the week from the state.
   *
   * <p>If the state has an error, the last good week stays on screen (the event editor shows the
   * error). If a click is waiting for an answer, this also opens the event editor.
   *
   * @param state the state to show
   */
  public void showState(CalenderState state) {
    if (state.getError() != null) { // errors are shown by the form, keep drawing the last good week
      return;
    }
    blocks = state.getBlocks();
    dayStartMinute = state.getDayStartMinute();
    dayEndMinute = state.getDayEndMinute();
    selectedId = state.getEventId();
    grid.revalidate(); // the number of hours shown can change with the blocks
    grid.repaint();
    if (openEditorOnNextState) {
      openEditorOnNextState = false;
      openEditor();
    }
  }

  // Shows the event editor in its own window, which fills itself from the same view model
  // The window is built once and reused, so the editor only registers as a listener once
  private void openEditor() {
    if (editorDialog == null) {
      Window owner = SwingUtilities.getWindowAncestor(this);
      editorDialog = new JDialog(owner, "Edit event", Dialog.ModalityType.MODELESS);
      editorDialog.add(new EventEditorView(viewModel, controller));
      editorDialog.pack();
      placeEditorBeside(owner);
      // closing the editor window (its X button) hides it; tell the listeners
      editorDialog.addComponentListener(
          new ComponentAdapter() {
            @Override
            public void componentHidden(ComponentEvent e) {
              notifyEditorOpen(false);
            }
          });
    }
    editorDialog.setVisible(true);
    editorDialog.toFront();
    notifyEditorOpen(true); // straight away, so Generate is off before anything else can happen
  }

  /**
   * Registers code to run when the event editor window opens (true) or closes (false).
   *
   * <p>Lets the app, for example, turn off Generate while an event is being edited, without this
   * view knowing about the scheduler screen.
   *
   * @param listener called with true when the editor opens and false when it closes
   */
  public void addEditorOpenListener(Consumer<Boolean> listener) {
    editorOpenListeners.add(listener);
  }

  private void notifyEditorOpen(boolean open) {
    for (Consumer<Boolean> listener : editorOpenListeners) {
      listener.accept(open);
    }
  }

  // Puts the editor to the right of the calendar window so the week stays clickable.
  // If there is no room on the right, it goes below the window, and failing that, in the screen's
  // top right corner.
  private void placeEditorBeside(Window owner) {
    if (owner == null) {
      editorDialog.setLocationRelativeTo(null);
      return;
    }
    java.awt.Rectangle screen =
        GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    int gap = 8;
    int rightX = owner.getX() + owner.getWidth() + gap;
    int belowY = owner.getY() + owner.getHeight() + gap;
    if (rightX + editorDialog.getWidth() <= screen.x + screen.width) {
      editorDialog.setLocation(rightX, owner.getY());
    } else if (belowY + editorDialog.getHeight() <= screen.y + screen.height) {
      editorDialog.setLocation(owner.getX(), belowY);
    } else {
      editorDialog.setLocation(screen.x + screen.width - editorDialog.getWidth(), screen.y);
    }
  }

  // The drawn week. It is as tall as its hours need, and the scroll pane scrolls it.
  private class Grid extends JPanel implements Scrollable {
    Grid() {
      setBackground(Color.WHITE);
    }

    @Override
    public Dimension getPreferredSize() {
      int hours = lastHour() - firstHour();
      return new Dimension(760, HEADER_HEIGHT + hours * hourHeight() + BOTTOM_PADDING);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
      return new Dimension(760, 420);
    }

    @Override
    public int getScrollableUnitIncrement(
        java.awt.Rectangle visible, int orientation, int direction) {
      return hourHeight() / 4;
    }

    @Override
    public int getScrollableBlockIncrement(
        java.awt.Rectangle visible, int orientation, int direction) {
      return hourHeight() * 2;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
      return true;
    }

    // Every hour is the same height whatever the window or the interval: the height that makes the
    // default 09:00 to 21:00 day fill the calendar when the window is full screen. A smaller window
    // or a
    // longer interval therefore scrolls instead of squashing the blocks.
    private int hourHeight() {
      Window window = SwingUtilities.getWindowAncestor(scrollPane);
      if (window == null || scrollPane.getViewport().getHeight() <= 0) {
        return FALLBACK_HOUR_HEIGHT;
      }
      // what the window spends on things other than the calendar (title bar, top bar, borders)
      int overhead = window.getHeight() - scrollPane.getViewport().getHeight();
      int fullScreenHeight =
          GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height;
      int fit = (fullScreenHeight - overhead - HEADER_HEIGHT - BOTTOM_PADDING) / DEFAULT_DAY_HOURS;
      return Math.max(MIN_HOUR_HEIGHT, Math.min(MAX_HOUR_HEIGHT, fit));
    }

    // never stretch: the grid is only as tall as its hours need, extra hours make it scroll
    @Override
    public boolean getScrollableTracksViewportHeight() {
      return false;
    }

    // Drawing
    @Override
    protected void paintComponent(Graphics graphics) {
      super.paintComponent(graphics);
      Graphics2D g = (Graphics2D) graphics.create();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g.setRenderingHint(
          RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

      int firstHour = firstHour();
      int lastHour = lastHour();
      FontMetrics metrics = g.getFontMetrics();

      // day headings
      double columnWidth = columnWidth();
      for (int d = 0; d < DAYS.length; d++) {
        int x = (int) (TIME_COLUMN_WIDTH + d * columnWidth);
        g.setColor(Color.DARK_GRAY);
        g.drawString(
            DAYS[d], x + (int) (columnWidth - metrics.stringWidth(DAYS[d])) / 2, HEADER_HEIGHT - 9);
      }

      // hour lines and time labels
      for (int h = firstHour; h <= lastHour; h++) {
        int y = minuteToY(h * 60, firstHour, lastHour);
        g.setColor(GRID_COLOR);
        g.drawLine(TIME_COLUMN_WIDTH, y, getWidth(), y);
        g.setColor(Color.GRAY);
        g.drawString(String.format("%02d:00", h), 8, y + metrics.getAscent() / 2 - 1);
      }

      // day dividers
      g.setColor(GRID_COLOR);
      for (int d = 0; d <= DAYS.length; d++) {
        int x = (int) (TIME_COLUMN_WIDTH + d * columnWidth);
        g.drawLine(x, HEADER_HEIGHT, x, getHeight());
      }

      // blocks
      for (CalenderState.BlockRow block : blocks) {
        Shape box = boundsOf(block, firstHour, lastHour);
        g.setColor(block.isFixed() ? FIXED_COLOR : FLEXIBLE_COLOR);
        g.fill(box);
        if (block.getId().equals(selectedId)) {
          g.setColor(Color.BLACK);
          g.setStroke(new BasicStroke(2.5f));
          g.draw(box);
          g.setStroke(new BasicStroke(1f));
        }
        // title (wrapped onto as many lines as it needs) and start time, clipped to the box
        Graphics2D clipped = (Graphics2D) g.create();
        clipped.clip(box);
        clipped.setColor(Color.WHITE);
        java.awt.Rectangle area = box.getBounds();
        int textX = area.x + TEXT_PADDING;
        int textY = area.y + metrics.getAscent() + 3;
        for (String line : blockLines(block, metrics, area)) {
          clipped.drawString(line, textX, textY);
          textY += metrics.getHeight();
        }
        clipped.dispose();
      }
      g.dispose();
    }

    // Layout helpers
    private double columnWidth() {
      return (getWidth() - TIME_COLUMN_WIDTH) / (double) DAYS.length;
    }

    // earliest hour shown: the schedule's day start, or earlier if a block starts before it
    private int firstHour() {
      int first = dayStartMinute / 60;
      for (CalenderState.BlockRow b : blocks) {
        first = Math.min(first, b.getStartMinute() / 60);
      }
      return first;
    }

    // latest hour shown: the schedule's day end, or later if a block ends after it (never past
    // midnight)
    private int lastHour() {
      int last = (dayEndMinute + 59) / 60;
      for (CalenderState.BlockRow b : blocks) {
        int end = Math.min(b.getStartMinute() + b.getDurationMinutes(), 24 * 60);
        last = Math.max(last, (end + 59) / 60);
      }
      return last;
    }

    private int minuteToY(int minute, int firstHour, int lastHour) {
      return HEADER_HEIGHT + (int) ((minute - firstHour * 60) * (hourHeight() / 60.0));
    }

    // the rectangle a block is drawn in
    private java.awt.Rectangle boundsOf(CalenderState.BlockRow block, int firstHour, int lastHour) {
      double columnWidth = columnWidth();
      int x = (int) (TIME_COLUMN_WIDTH + (block.getWeekdayIndex() - 1) * columnWidth) + 2;
      int top = minuteToY(block.getStartMinute(), firstHour, lastHour);
      int endMinute = Math.min(block.getStartMinute() + block.getDurationMinutes(), 24 * 60);
      int bottom = minuteToY(endMinute, firstHour, lastHour);
      return new java.awt.Rectangle(
          x, top + 1, (int) columnWidth - 4, Math.max(bottom - top - 2, 4));
    }

    // the block drawn at this point, or null if the click landed on empty space
    private CalenderState.BlockRow blockAt(int x, int y) {
      int firstHour = firstHour();
      int lastHour = lastHour();
      for (CalenderState.BlockRow block : blocks) {
        if (boundsOf(block, firstHour, lastHour).contains(x, y)) {
          return block;
        }
      }
      return null;
    }
  }

  // The lines of text drawn inside a block: the title wrapped to the block's width, then the start
  // time if there is room for it. If the title needs more lines than the block can show, the last
  // line that fits ends in "...".
  private static List<String> blockLines(
      CalenderState.BlockRow block, FontMetrics metrics, java.awt.Rectangle area) {
    int width = area.width - 2 * TEXT_PADDING;
    int linesThatFit = Math.max(1, (area.height - 3) / metrics.getHeight());
    List<String> title = wrap(block.getTitle(), metrics, width);

    List<String> lines = new ArrayList<>();
    if (title.size() <= linesThatFit) {
      lines.addAll(title);
      if (title.size() < linesThatFit) {
        lines.add(block.getTimeLabel()); // only when there is a line left over
      }
      return lines;
    }
    lines.addAll(title.subList(0, linesThatFit - 1));
    lines.add(withEllipsis(title.get(linesThatFit - 1), metrics, width));
    return lines;
  }

  // Splits text into lines no wider than width, breaking between words. A word that is wider than
  // the whole line on its own is broken between letters.
  private static List<String> wrap(String text, FontMetrics metrics, int width) {
    List<String> lines = new ArrayList<>();
    String line = "";
    for (String word : text.strip().split("\\s+")) {
      String joined = line.isEmpty() ? word : line + " " + word;
      if (metrics.stringWidth(joined) <= width) {
        line = joined;
        continue;
      }
      if (!line.isEmpty()) {
        lines.add(line);
      }
      line = word;
      // break a word that is too long for a line by itself
      while (metrics.stringWidth(line) > width && line.length() > 1) {
        int cut = line.length() - 1;
        while (cut > 1 && metrics.stringWidth(line.substring(0, cut)) > width) {
          cut--;
        }
        lines.add(line.substring(0, cut));
        line = line.substring(cut);
      }
    }
    if (!line.isEmpty()) {
      lines.add(line);
    }
    return lines;
  }

  // The line shortened as needed so that it still fits with "..." on the end
  private static String withEllipsis(String line, FontMetrics metrics, int width) {
    String shortened = line;
    while (!shortened.isEmpty() && metrics.stringWidth(shortened + "...") > width) {
      shortened = shortened.substring(0, shortened.length() - 1);
    }
    return shortened.strip() + "...";
  }
}
