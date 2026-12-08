package view;

import interface_adapter.song_collection.SongCollectionState;
import interface_adapter.song_collection.SongCollectionViewModel;
import interface_adapter.song_collection.SongCollectionViewModelListener;
import interface_adapter.song_collection.SongRow;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;

/**
 * The View that shows a collection of songs, such as search results or the songs on a playlist.
 * Supports live filtering, multi-select, and a 3-dot/right-click context menu.
 */
public class SongCollectionView extends JPanel implements SongCollectionViewModelListener {

  private static final String[] COLUMNS = {"#", "Title", "Artist", "Album", "Year", "..."};
  private static final int[] COLUMN_WIDTHS = {30, 230, 180, 200, 55, 36};
  private static final int MENU_COLUMN_INDEX = 5;
  private static final int ROW_HEIGHT = 28;
  private static final String[] FILTER_FIELDS = {"All", "Title", "Artist", "Album", "Year"};

  private final SongCollectionViewModel songCollectionViewModel;

  private final JLabel message;
  private final JTextField filterField = new JTextField(18) {
    @Override
    protected void paintComponent(Graphics g) {
      super.paintComponent(g);
      if (getText().isEmpty()) {
        final Graphics g2 = g.create();
        g2.setColor(Color.GRAY);
        final int y = (getHeight() + g2.getFontMetrics().getAscent()
                - g2.getFontMetrics().getDescent()) / 2;
        g2.drawString("Type to filter...", getInsets().left + 2, y);
        g2.dispose();
      }
    }
  };
  private final JComboBox<String> filterFieldCombo = new JComboBox<>(FILTER_FIELDS);
  private final JButton clearFilterButton = new JButton("Clear");

  private final DefaultTableModel songsModel;
  private final TableRowSorter<DefaultTableModel> rowSorter;
  private final JTable songsTable;

  private final JPopupMenu rowMenu = new JPopupMenu();
  private final JMenuItem addToPlaylistItem = new JMenuItem("Add to Playlist...");
  private final JMenuItem newPlaylistItem = new JMenuItem("New Playlist from Selection...");
  private final JMenuItem recommendItem = new JMenuItem("Get Recommendations from Selection");
  private final JMenuItem removeFromPlaylistItem = new JMenuItem("Remove from Playlist");
  private final JMenuItem openInSpotifyItem = new JMenuItem("Open in Spotify");
  private final JMenuItem copyInfoItem = new JMenuItem("Copy Song Info");

  private Runnable addToPlaylistAction;
  private Runnable newPlaylistFromSelectionAction;
  private Runnable recommendSelectionAction;
  private Runnable removeFromPlaylistAction;
  private Runnable openInSpotifyAction;
  private Runnable copySongInfoAction;

  /**
   * Creates the view and subscribes it to the given view model.
   *
   * @param songCollectionViewModel the view model whose state this view displays
   */
  public SongCollectionView(SongCollectionViewModel songCollectionViewModel) {
    this.songCollectionViewModel = songCollectionViewModel;
    this.songCollectionViewModel.addListener(this);

    message = new JLabel(" ", SwingConstants.CENTER);

    songsModel = new DefaultTableModel(COLUMNS, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };
    rowSorter = new TableRowSorter<>(songsModel);
    rowSorter.setSortable(MENU_COLUMN_INDEX, false);

    songsTable = createSongsTable();
    buildPopupMenu();
    wireFilterControls();
    wireTableMouseActions();

    final JPanel header = new JPanel(new BorderLayout(0, 6));
    header.add(message, BorderLayout.NORTH);
    header.add(buildFilterBar(), BorderLayout.SOUTH);

    this.setLayout(new BorderLayout(0, 8));
    this.add(header, BorderLayout.NORTH);
    this.add(new JScrollPane(songsTable), BorderLayout.CENTER);

    stateChanged();
  }

  private JPanel buildFilterBar() {
    final JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    bar.add(new JLabel("Filter by:"));
    bar.add(filterFieldCombo);
    bar.add(filterField);
    bar.add(clearFilterButton);
    return bar;
  }

  private JTable createSongsTable() {
    final JTable table = new JTable(songsModel);
    table.setRowSorter(rowSorter);
    table.setRowHeight(ROW_HEIGHT);
    table.setFillsViewportHeight(true);
    table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    table.getTableHeader().setReorderingAllowed(false);

    final TableColumnModel columns = table.getColumnModel();
    for (int i = 0; i < COLUMN_WIDTHS.length; i++) {
      columns.getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
    }

    final DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
    centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
    columns.getColumn(MENU_COLUMN_INDEX).setCellRenderer(centerRenderer);
    columns.getColumn(MENU_COLUMN_INDEX).setMaxWidth(42);
    return table;
  }

  private void buildPopupMenu() {
    rowMenu.add(addToPlaylistItem);
    rowMenu.add(newPlaylistItem);
    rowMenu.add(recommendItem);
    rowMenu.add(removeFromPlaylistItem);
    rowMenu.addSeparator();
    rowMenu.add(openInSpotifyItem);
    rowMenu.add(copyInfoItem);

    addToPlaylistItem.addActionListener(runAction(() -> addToPlaylistAction));
    newPlaylistItem.addActionListener(runAction(() -> newPlaylistFromSelectionAction));
    recommendItem.addActionListener(runAction(() -> recommendSelectionAction));
    removeFromPlaylistItem.addActionListener(runAction(() -> removeFromPlaylistAction));
    openInSpotifyItem.addActionListener(runAction(() -> openInSpotifyAction));
    copyInfoItem.addActionListener(runAction(() -> copySongInfoAction));
  }

  private ActionListener runAction(java.util.function.Supplier<Runnable> supplier) {
    return new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent evt) {
        final Runnable action = supplier.get();
        if (action != null) {
          action.run();
        }
      }
    };
  }

  private void wireFilterControls() {
    filterField.getDocument().addDocumentListener(new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent evt) {
        applyRowFilter();
      }

      @Override
      public void removeUpdate(DocumentEvent evt) {
        applyRowFilter();
      }

      @Override
      public void changedUpdate(DocumentEvent evt) {
        applyRowFilter();
      }
    });

    filterFieldCombo.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent evt) {
        applyRowFilter();
      }
    });

    clearFilterButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent evt) {
        filterField.setText("");
        filterFieldCombo.setSelectedIndex(0);
      }
    });
  }

  private void wireTableMouseActions() {
    songsTable.addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent evt) {
        handlePopup(evt);
      }

      @Override
      public void mouseReleased(MouseEvent evt) {
        handlePopup(evt);
      }

      @Override
      public void mouseClicked(MouseEvent evt) {
        if (!SwingUtilities.isLeftMouseButton(evt)) {
          return;
        }
        final int viewRow = songsTable.rowAtPoint(evt.getPoint());
        final int viewCol = songsTable.columnAtPoint(evt.getPoint());
        if (viewRow >= 0 && songsTable.convertColumnIndexToModel(viewCol)
                == MENU_COLUMN_INDEX) {
          ensureRowSelected(viewRow);
          showRowMenu(evt);
        }
      }

      private void handlePopup(MouseEvent evt) {
        if (!evt.isPopupTrigger()) {
          return;
        }
        final int viewRow = songsTable.rowAtPoint(evt.getPoint());
        if (viewRow >= 0) {
          ensureRowSelected(viewRow);
          showRowMenu(evt);
        }
      }
    });
  }

  private void ensureRowSelected(int viewRow) {
    if (!songsTable.isRowSelected(viewRow)) {
      songsTable.setRowSelectionInterval(viewRow, viewRow);
    }
  }

  private void showRowMenu(MouseEvent evt) {
    final SongCollectionState state = songCollectionViewModel.getState();
    final int selectedCount = songsTable.getSelectedRowCount();
    final boolean hasSelection = selectedCount > 0;

    addToPlaylistItem.setEnabled(hasSelection);
    newPlaylistItem.setEnabled(hasSelection);
    recommendItem.setEnabled(hasSelection);
    removeFromPlaylistItem.setEnabled(hasSelection && state.isActivePlaylistEditable());
    openInSpotifyItem.setEnabled(hasSelection);
    copyInfoItem.setEnabled(hasSelection);

    rowMenu.show(songsTable, evt.getX(), evt.getY());
  }

  private void applyRowFilter() {
    final String text = filterField.getText().trim();
    if (text.isEmpty()) {
      rowSorter.setRowFilter(null);
      return;
    }
    final String pattern = "(?i)" + Pattern.quote(text);
    final int selectedField = filterFieldCombo.getSelectedIndex();
    if (selectedField == 0) {
      rowSorter.setRowFilter(RowFilter.regexFilter(pattern, 1, 2, 3, 4));
    } else {
      rowSorter.setRowFilter(RowFilter.regexFilter(pattern, selectedField));
    }
  }

  public boolean isFilterActive() {
    return !filterField.getText().trim().isEmpty();
  }

  public int getSelectedRowIndex() {
    final int[] rows = getSelectedModelRowIndices();
    return rows.length == 0 ? -1 : rows[0];
  }

  public int[] getSelectedModelRowIndices() {
    final int[] viewRows = songsTable.getSelectedRows();
    final int[] modelRows = new int[viewRows.length];
    for (int i = 0; i < viewRows.length; i++) {
      modelRows[i] = songsTable.convertRowIndexToModel(viewRows[i]);
    }
    return modelRows;
  }

  public int[] getVisibleModelRowIndices() {
    final int count = songsTable.getRowCount();
    final int[] modelRows = new int[count];
    for (int i = 0; i < count; i++) {
      modelRows[i] = songsTable.convertRowIndexToModel(i);
    }
    return modelRows;
  }

  public void setAddToPlaylistAction(Runnable action) {
    this.addToPlaylistAction = action;
  }

  public void setNewPlaylistFromSelectionAction(Runnable action) {
    this.newPlaylistFromSelectionAction = action;
  }

  public void setRecommendSelectionAction(Runnable action) {
    this.recommendSelectionAction = action;
  }

  public void setRemoveFromPlaylistAction(Runnable action) {
    this.removeFromPlaylistAction = action;
  }

  public void setOpenInSpotifyAction(Runnable action) {
    this.openInSpotifyAction = action;
  }

  public void setCopySongInfoAction(Runnable action) {
    this.copySongInfoAction = action;
  }

  /**
   * Shows that new songs are on their way, e.g. "Searching...". The songs replace this
   * message when they arrive.
   *
   * @param pendingMessage the message to show until then
   */
  public void showPending(String pendingMessage) {
    message.setText(pendingMessage);
  }

  @Override
  public void stateChanged() {
    final SongCollectionState state = songCollectionViewModel.getState();

    final String text = state.getMessage();
    message.setText(text == null || text.isEmpty() ? " " : text);

    songsModel.setRowCount(0);

    int position = 1;
    for (SongRow song : state.getSongs()) {
      songsModel.addRow(new Object[] {
              position++,
              song.getTitle(),
              song.getArtists(),
              song.getAlbum(),
              song.getReleaseYear(),
              "..."
      });
    }
    applyRowFilter();
  }
}