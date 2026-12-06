package view;

import com.formdev.flatlaf.icons.FlatSearchIcon;
import interfaceadapter.search.SearchController;
import interfaceadapter.search.SearchState;
import interfaceadapter.search.SearchViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * The search screen (wireframe 03, US-03): a search field that runs on Enter or the Search
 * button, then either a list of results (ticker, name, exchange) or a message card for an empty
 * search, no matches, or the data service being offline. Clicking a result opens Stock detail.
 */
public class SearchView extends JPanel implements PropertyChangeListener {

  private static final int ROW_HEIGHT = 60;
  private static final int NAME_COLUMN_WIDTH = 244;

  private final Consumer<String> openStock;
  private final JTextField queryField = Theme.textField();
  private final JButton searchButton = Theme.primaryButton("Search");
  private final JLabel summary = Theme.small("");
  private final JPanel resultsList = column();
  private final JLabel hint = Theme.footnote("Click a result to open Stock detail.");
  private final JLabel messageTitle = Theme.bodyBold("");
  private final JLabel messageBody = Theme.small("");
  private final JButton retryButton = Theme.linkButton("Retry", 13, true, Theme.TEXT);
  private final JComponent messageCard;
  private final List<JButton> resultButtons = new ArrayList<>();
  private SearchController controller;

  /**
   * Builds the screen.
   *
   * @param viewModel what to show; the view redraws whenever it changes
   * @param openStock called with a ticker when the user clicks a result
   */
  public SearchView(SearchViewModel viewModel, Consumer<String> openStock) {
    super(new BorderLayout());
    this.openStock = openStock;
    viewModel.addPropertyChangeListener(this);
    setBackground(Theme.BACKGROUND);
    setBorder(BorderFactory.createEmptyBorder(48, 40, 40, 344));

    queryField.putClientProperty("JTextField.placeholderText", "Search by ticker or company");
    // The placeholder disappears once something is typed, so screen readers get a name too
    queryField.getAccessibleContext().setAccessibleName("Search by ticker or company");
    queryField.putClientProperty("JTextField.leadingIcon", new FlatSearchIcon());
    queryField.putClientProperty("JTextField.showClearButton", true);
    queryField.addActionListener(e -> runSearch(queryField.getText()));
    searchButton.addActionListener(e -> runSearch(queryField.getText()));
    retryButton.addActionListener(e -> runSearch(viewModel.getState().query()));
    messageCard = buildMessageCard();

    JPanel content = column();
    content.add(Theme.h1("Search"));
    content.add(Box.createVerticalStrut(24));
    content.add(searchBar());
    content.add(Box.createVerticalStrut(24));
    content.add(summary);
    content.add(Box.createVerticalStrut(12));
    content.add(resultsList);
    content.add(messageCard);
    content.add(Box.createVerticalStrut(16));
    content.add(hint);
    add(content, BorderLayout.NORTH);

    render(viewModel.getState());
  }

  /**
   * Connects the view to the search use case. Called by {@code AppBuilder.addSearchUseCase()}.
   *
   * @param controller runs searches
   */
  public void setSearchController(SearchController controller) {
    this.controller = controller;
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    if ("state".equals(evt.getPropertyName())) {
      render((SearchState) evt.getNewValue());
    }
  }

  private void runSearch(String query) {
    if (controller != null) {
      controller.search(query);
    }
  }

  private void render(SearchState state) {
    // Back to the start, for example after logout: the typed text goes too.
    if (state.equals(SearchState.initial())) {
      queryField.setText("");
    }
    resultsList.removeAll();
    resultButtons.clear();
    for (SearchState.Row row : state.results()) {
      JButton button = resultRow(row);
      resultButtons.add(button);
      resultsList.add(button);
    }
    summary.setText(state.summary());
    summary.setVisible(state.hasResults());
    resultsList.setVisible(state.hasResults());
    hint.setVisible(state.hasResults());

    messageCard.setVisible(!state.hasResults());
    messageTitle.setText(state.messageTitle());
    messageBody.setText(state.messageBody());
    retryButton.setVisible(state.retryable());

    revalidate();
    repaint();
  }

  private JComponent searchBar() {
    JPanel bar = new JPanel(new BorderLayout(12, 0));
    bar.setOpaque(false);
    bar.setAlignmentX(LEFT_ALIGNMENT);
    queryField.setPreferredSize(new Dimension(0, 52));
    bar.add(queryField, BorderLayout.CENTER);
    bar.add(searchButton, BorderLayout.EAST);
    bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
    return bar;
  }

  private JButton resultRow(SearchState.Row row) {
    JPanel tickerAndName = column();
    tickerAndName.add(Theme.bodyBold(row.ticker()));
    tickerAndName.add(Box.createVerticalStrut(4));
    tickerAndName.add(Theme.small(row.name()));
    tickerAndName.setPreferredSize(new Dimension(NAME_COLUMN_WIDTH, 36));

    JPanel exchange = column();
    exchange.add(Theme.small(row.exchange()));

    JButton button = Theme.flatButton("", false);
    button.setBackground(Theme.BACKGROUND);
    button.setLayout(new BorderLayout());
    button.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    button.add(tickerAndName, BorderLayout.WEST);
    button.add(exchange, BorderLayout.CENTER);
    button.setAlignmentX(LEFT_ALIGNMENT);
    button.setPreferredSize(new Dimension(0, ROW_HEIGHT));
    button.setMaximumSize(new Dimension(Integer.MAX_VALUE, ROW_HEIGHT));
    button.getAccessibleContext().setAccessibleName(row.ticker() + ", " + row.name());
    button.addActionListener(e -> openStock.accept(row.ticker()));
    return button;
  }

  private JComponent buildMessageCard() {
    JPanel text = column();
    text.add(messageTitle);
    text.add(Box.createVerticalStrut(8));
    text.add(messageBody);
    text.add(Box.createVerticalStrut(4));
    text.add(retryButton);

    RoundedPanel card = new RoundedPanel(new BorderLayout(), Theme.SURFACE, 16);
    card.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));
    card.setAlignmentX(LEFT_ALIGNMENT);
    card.add(text, BorderLayout.CENTER);
    card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
    return card;
  }

  private static JPanel column() {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setOpaque(false);
    panel.setAlignmentX(LEFT_ALIGNMENT);
    return panel;
  }

  // ---- For tests ----

  JTextField queryField() {
    return queryField;
  }

  JButton searchButton() {
    return searchButton;
  }

  JButton retryButton() {
    return retryButton;
  }

  List<JButton> resultButtons() {
    return List.copyOf(resultButtons);
  }

  String messageTitle() {
    return messageCard.isVisible() ? messageTitle.getText() : null;
  }
}
