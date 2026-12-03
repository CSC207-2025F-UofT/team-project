package view;

import app.SignUpApp;
import entity.Transaction;
import entity.TransactionType;
import frameworks_and_drivers.currency.*;
import interface_adapter.change_currency.*;
import interface_adapter.transactions.TransactionDashboardController;
import interface_adapter.transactions.TransactionDashboardViewModel;
import org.json.JSONArray;
import use_case.change_currency.*;
import app.LoginApp;
import app.MultiUserManager;
import interface_adapter.login.LoginViewModel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;

/** Swing-only presentation. It renders View Model state and forwards user actions to the Controller. */
public final class FinanceTrackerView extends JFrame {
  private final TransactionDashboardController controller;
  private final TransactionDashboardViewModel viewModel;
  private final JComboBox<String> users = new JComboBox<>();
  private final DefaultListModel<Transaction> incomeRows = new DefaultListModel<>();
  private final DefaultListModel<Transaction> expenseRows = new DefaultListModel<>();
  private final JList<Transaction> incomeList = new JList<>(incomeRows);
  private final JList<Transaction> expenseList = new JList<>(expenseRows);
  private final JLabel incomeTotal = new JLabel();
  private final JLabel expenseTotal = new JLabel();
  private final JLabel balance = new JLabel();
  private boolean updatingUsers;
  private final MultiUserManager manager;
  // Identity keys avoid collisions when different accounts reuse transaction IDs.
  private final Map<Transaction, String> transactionDisplayText = new IdentityHashMap<>();
  private SwingWorker<Map<Transaction, String>, Void> currencyDisplayWorker;
  private String[] cachedCurrencyList;
  private CurrencySymbolDataAccess cachedCurrencySymbols;

  public FinanceTrackerView(TransactionDashboardController controller,
                            TransactionDashboardViewModel viewModel, MultiUserManager manager) {
    this.controller = controller;
    this.viewModel = viewModel;
    buildWindow();
    controller.loadUsers();
    try {
      refresh();
    } catch (IOException | InterruptedException e) {
      if (e instanceof InterruptedException) {
        Thread.currentThread().interrupt();
      }
      throw new RuntimeException(e);
    }
    if (viewModel.isError()) showMessage();
    if (users.getItemCount() > 0) {
      users.setSelectedIndex(0);
      try {
        loadSelectedUser();
      } catch (IOException | InterruptedException e) {
        if (e instanceof InterruptedException) {
          Thread.currentThread().interrupt();
        }
        throw new RuntimeException(e);
      }
    }
    this.manager = manager;
    setVisible(true);
  }

  private void buildWindow() {
    setTitle("Finance Tracker");
    setSize(1200, 700);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

    JPanel root = new JPanel(new BorderLayout(18, 18));
    root.setBorder(new EmptyBorder(24, 28, 24, 28));
    root.setBackground(new Color(245, 247, 250));

    JLabel heading = new JLabel("Finance Tracker");
    heading.setFont(new Font("SansSerif", Font.BOLD, 28));
    JLabel subtitle = new JLabel("Your financial overview");
    subtitle.setForeground(new Color(100, 110, 125));

    JPanel top = new JPanel(new BorderLayout());
    top.setOpaque(false);
    JPanel titles = new JPanel();
    titles.setOpaque(false);
    titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
    titles.add(heading);
    titles.add(subtitle);

    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
    actions.setOpaque(false);
    users.addActionListener(event -> {
      if (!updatingUsers) {
        try {
          loadSelectedUser();
        } catch (IOException e) {
          throw new RuntimeException(e);
        } catch (InterruptedException e) {
          throw new RuntimeException(e);
        }
      }
    });
    actions.add(new JLabel("Account:"));
    actions.add(users);
    JButton add = new JButton("Add Transaction");
    add.addActionListener(event -> {
      try {
        showAddDialog();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    });
    actions.add(add);
    // addPlaceholderButton(actions, "Login");
    // addPlaceholderButton(actions, "Sign Up");
    // addPlaceholderButton(actions, "Change Currency");

    JButton changeCurrency = new JButton("Change Currency");
    changeCurrency.addActionListener(event -> {
      try {
        showCurrencyDialog();
      } catch (IOException | InterruptedException e) {
        throw new RuntimeException(e);
      }
    });
    actions.add(changeCurrency);

    JButton login = new JButton("Login");
    login.addActionListener(e -> {
      LoginViewModel model = LoginApp.open();
      if (model.isSuccessful()) {
        manager.login(model.getId());
        controller.loadUsers();
        try {
          refresh();
        } catch (IOException ex) {
          throw new RuntimeException(ex);
        } catch (InterruptedException ex) {
          throw new RuntimeException(ex);
        }
      }
    });
    actions.add(login);
    JButton signUp = new JButton("Sign Up");
    signUp.addActionListener(event -> SignUpApp.open());
    actions.add(signUp);

    // addPlaceholderButton(actions, "Change Currency");

    addPlaceholderButton(actions, "Upload Receipt");
    top.add(titles, BorderLayout.WEST);
    top.add(actions, BorderLayout.EAST);
    root.add(top, BorderLayout.NORTH);

    incomeList.setCellRenderer(transactionRenderer());
    expenseList.setCellRenderer(transactionRenderer());
    JPanel lists = new JPanel(new GridLayout(1, 2, 18, 0));
    lists.setOpaque(false);
    lists.add(transactionPanel("Income", incomeList, TransactionType.INCOME));
    lists.add(transactionPanel("Expenses", expenseList, TransactionType.EXPENSE));
    root.add(lists, BorderLayout.CENTER);

    JPanel totals = new JPanel(new GridLayout(1, 3, 18, 0));
    totals.setBackground(Color.WHITE);
    totals.setBorder(new LineBorder(new Color(220, 226, 234), 1, true));
    styleTotal(incomeTotal, new Color(30, 140, 85));
    styleTotal(expenseTotal, new Color(190, 65, 65));
    styleTotal(balance, new Color(35, 48, 65));
    totals.add(incomeTotal);
    totals.add(expenseTotal);
    totals.add(balance);
    root.add(totals, BorderLayout.SOUTH);
    setContentPane(root);
  }

  private void showCurrencyDialog() throws IOException, InterruptedException {
    String defaultCurrency = this.getDefaultCurrency();
    JComboBox<String> currencies = new JComboBox<>(this.getCurrencyList());
    currencies.setSelectedItem(defaultCurrency);

    JOptionPane.showMessageDialog(this,
        new Object[]{"Default Currency: " + defaultCurrency, currencies});

    String currencyCode = currencies.getSelectedItem().toString();
    updateCurrency(currencyCode);
    loadSelectedUser();
  }

  private void addPlaceholderButton(JPanel actions, String feature) {
    JButton button = new JButton(feature);
    button.addActionListener(event -> JOptionPane.showMessageDialog(this,
        feature + " is a placeholder for now. The team can implement this feature later.",
        "Coming Soon", JOptionPane.INFORMATION_MESSAGE));
    actions.add(button);
  }

  private void styleTotal(JLabel label, Color color) {
    label.setFont(new Font("SansSerif", Font.BOLD, 17));
    label.setForeground(color);
    label.setBorder(new EmptyBorder(18, 18, 18, 18));
  }

  private JPanel transactionPanel(String title, JList<Transaction> list, TransactionType type) {
    JPanel panel = new JPanel(new BorderLayout(0, 10));
    panel.setOpaque(false);
    JLabel label = new JLabel(title);
    label.setFont(new Font("SansSerif", Font.BOLD, 19));
    panel.add(label, BorderLayout.NORTH);
    JPanel body = new JPanel(new BorderLayout(0, 10));
    body.setBackground(Color.WHITE);
    body.setBorder(new EmptyBorder(12, 12, 12, 12));
    body.add(new JScrollPane(list), BorderLayout.CENTER);
    JButton delete = new JButton("Delete Selected");
    delete.addActionListener(event -> {
      try {
        deleteSelected(type, list);
      } catch (IOException e) {
        throw new RuntimeException(e);
      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }
    });
    body.add(delete, BorderLayout.SOUTH);
    panel.add(body, BorderLayout.CENTER);
    return panel;
  }

  /**
   * The renderer is deliberately cheap: Swing may call it many times while
   * scrolling or repainting. Currency conversion and I/O happen in a worker.
   */
  private ListCellRenderer<? super Transaction> transactionRenderer() {
    return (list, transaction, index, selected, focus) -> {
      String display = transactionDisplayText.get(transaction);
      if (display == null) {
        display = transaction.getDate() + " | " + transaction.getDescription()
            + " | " + transaction.getCurrency() + " "
            + transaction.getAmount().toPlainString() + " | Loading conversion...";
      }
      JLabel label = new JLabel(display);
      label.setOpaque(true);
      label.setBorder(new EmptyBorder(7, 7, 7, 7));
      label.setBackground(selected ? new Color(215, 230, 248) : Color.WHITE);
      return label;
    };
  }

  /** Loads display-only converted values away from Swing's Event Dispatch Thread. */
  private void refreshTransactionLabels() {
    if (currencyDisplayWorker != null) {
      currencyDisplayWorker.cancel(true);
    }
    transactionDisplayText.clear();

    Object selected = users.getSelectedItem();
    if (selected == null) {
      incomeList.repaint();
      expenseList.repaint();
      return;
    }

    final String selectedAccountLabel = selected.toString();
    final List<Transaction> transactions = new ArrayList<>();
    transactions.addAll(viewModel.getIncome());
    transactions.addAll(viewModel.getExpenses());

    currencyDisplayWorker = new SwingWorker<Map<Transaction, String>, Void>() {
      @Override
      protected Map<Transaction, String> doInBackground() throws Exception {
        Map<Transaction, String> labels = new IdentityHashMap<>();
        String displayCurrency = getDefaultCurrencyFor(selectedAccountLabel);

        if (transactions.isEmpty()) return labels;

        // Fetch one observation range per distinct currency, not two HTTP
        // requests for every transaction. Bank of Canada rates are daily.
        LocalDate startDate = transactions.stream().map(Transaction::getDate)
            .min(LocalDate::compareTo).orElseThrow(IllegalStateException::new);
        LocalDate endDate = transactions.stream().map(Transaction::getDate)
            .max(LocalDate::compareTo).orElseThrow(IllegalStateException::new);
        Set<String> currenciesNeeded = new HashSet<>();
        currenciesNeeded.add(displayCurrency);
        for (Transaction transaction : transactions) {
          String code = transaction.getCurrency();
          currenciesNeeded.add(code == null || code.isBlank() ? displayCurrency : code);
        }

        Map<String, NavigableMap<LocalDate, BigDecimal>> ratesByCurrency = new HashMap<>();
        for (String currency : currenciesNeeded) {
          if (isCancelled()) return labels;
          if ("CAD".equals(currency)) continue;
          try {
            ratesByCurrency.put(currency,
                BankOfCanadaDataAccess.getCadPerUnitForRange(currency, startDate, endDate));
          } catch (IOException exception) {
            // Preserve the original transaction value if this currency cannot be fetched.
          }
        }


        for (Transaction transaction : transactions) {
          if (isCancelled()) return labels;
          String sourceCurrency = transaction.getCurrency();
          if (sourceCurrency == null || sourceCurrency.isBlank()) {
            sourceCurrency = displayCurrency;
          }

          String original = getSymbol(sourceCurrency)
              + transaction.getAmount().toPlainString();
          try {
            BigDecimal converted = transaction.getAmount();
            if (!sourceCurrency.equals(displayCurrency)) {
              BigDecimal sourceCadRate = "CAD".equals(sourceCurrency)
                  ? BigDecimal.ONE : BankOfCanadaDataAccess.getRateForDate(
                      ratesByCurrency.get(sourceCurrency), transaction.getDate());
              BigDecimal targetCadRate = "CAD".equals(displayCurrency)
                  ? BigDecimal.ONE : BankOfCanadaDataAccess.getRateForDate(
                      ratesByCurrency.get(displayCurrency), transaction.getDate());
              converted = transaction.getAmount()
                  .multiply(sourceCadRate)
                  .divide(targetCadRate, 10, java.math.RoundingMode.HALF_UP)
                  .setScale(2, java.math.RoundingMode.HALF_UP);
            }
            labels.put(transaction, transaction.getDate() + " | "
                + transaction.getDescription() + " | " + original + " | "
                + getSymbol(displayCurrency) + converted.toPlainString());
          } catch (IOException | ArithmeticException exception) {
            labels.put(transaction, transaction.getDate() + " | "
                + transaction.getDescription() + " | " + original
                + " | Conversion unavailable");
          }
        }
        return labels;
      }

      @Override
      protected void done() {
        if (isCancelled()) return;
        try {
          transactionDisplayText.clear();
          transactionDisplayText.putAll(get());
          incomeList.repaint();
          expenseList.repaint();
        } catch (Exception ignored) {
          // Keep the original transaction values visible if conversion fails.
          incomeList.repaint();
          expenseList.repaint();
        }
      }
    };
    currencyDisplayWorker.execute();
  }

  private String getDefaultCurrencyFor(String selectedAccountLabel) throws IOException {
    GetIDDataAccess ids = new GetIDDataAccess(selectedAccountLabel);
    int profileId = ids.getProfileID(selectedAccountLabel);
    int accountId = ids.getAccountID(selectedAccountLabel);
    if (profileId == 0 || accountId == 0) {
      throw new IOException("Unable to identify the selected account.");
    }
    ViewCurrencyDataAccess currencyData = new ViewCurrencyDataAccess(profileId, accountId);
    String currency = currencyData.getDefaultCurrency(profileId, accountId);
    if (currency == null || currency.equals("NaN")) {
      throw new IOException("Unable to retrieve the account currency.");
    }
    return currency;
  }

  private void loadSelectedUser() throws IOException, InterruptedException {
    Object selected = users.getSelectedItem();
    if (selected == null) return;
    controller.loadUser(selected.toString());
    refresh();
    if (viewModel.isError()) showMessage();
  }

  private void showAddDialog() throws IOException {
    JComboBox<String> type = new JComboBox<>(new String[]{"Income", "Expense"});
    JTextField amount = new JTextField();
    JTextField description = new JTextField();
    JTextField date = new JTextField(LocalDate.now().toString());
    JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
    form.add(new JLabel("Type:"));
    form.add(type);
    form.add(new JLabel("Amount:"));
    form.add(amount);
    form.add(new JLabel("Description:"));
    form.add(description);
    form.add(new JLabel("Date (YYYY-MM-DD):"));
    form.add(date);
    form.add(new JLabel("Transaction Currency:"));

    JComboBox<String> currencies = new JComboBox<>(this.getCurrencyList());
    currencies.setSelectedItem(this.getDefaultCurrency());
    form.add(currencies);

    int choice = JOptionPane.showConfirmDialog(this, form, "Add Transaction",
        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (choice != JOptionPane.OK_OPTION) return;

    try {
      TransactionType transactionType = type.getSelectedIndex() == 0
          ? TransactionType.INCOME : TransactionType.EXPENSE;

      String selectedCurrency = currencies.getSelectedItem().toString();

      controller.addTransaction(selectedUser(), transactionType,
          new BigDecimal(amount.getText().trim()), description.getText().trim(),
          LocalDate.parse(date.getText().trim()), selectedCurrency);
      refresh();
      showMessage();
    } catch (NumberFormatException exception) {
      showError("Enter a valid amount.");
    } catch (RuntimeException exception) {
      showError(exception.getMessage());
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    }
  }

  private void deleteSelected(TransactionType type, JList<Transaction> list) throws IOException, InterruptedException {
    Transaction selected = list.getSelectedValue();
    if (selected == null) {
      showError("Select a transaction first.");
      return;
    }
    int answer = JOptionPane.showConfirmDialog(this,
        "Delete " + selected.getDescription() + "?", "Confirm deletion",
        JOptionPane.YES_NO_OPTION);
    if (answer != JOptionPane.YES_OPTION) return;
    controller.deleteTransaction(selectedUser(), type, selected.getId());
    refresh();
    showMessage();
  }

  private String selectedUser() {
    Object selected = users.getSelectedItem();
    if (selected == null) throw new IllegalStateException("Select a user profile.");
    return selected.toString();
  }

  private void refresh() throws IOException, InterruptedException {
    String selected = (String) users.getSelectedItem();
    updatingUsers = true;
    users.removeAllItems();
    for (String user : viewModel.getUsers()) users.addItem(user);
    if (selected != null) users.setSelectedItem(selected);
    updatingUsers = false;

    incomeRows.clear();
    for (Transaction transaction : viewModel.getIncome()) incomeRows.addElement(transaction);
    expenseRows.clear();
    for (Transaction transaction : viewModel.getExpenses()) expenseRows.addElement(transaction);

    incomeTotal.setText("Income: $" + viewModel.getTotalIncome().toPlainString());
    expenseTotal.setText("Expenses: $" + viewModel.getTotalExpenses().toPlainString());
    balance.setText("Balance: $" + viewModel.getBalance().toPlainString());
    refreshTransactionLabels();
  }

  private void showMessage() {
    if (!viewModel.getMessage().isEmpty()) {
      JOptionPane.showMessageDialog(this, viewModel.getMessage(),
          "Finance Tracker", viewModel.isError()
              ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }
  }

  private void showError(String message) {
    JOptionPane.showMessageDialog(this, message, "Finance Tracker",
        JOptionPane.ERROR_MESSAGE);
  }

  public GetIDViewModel getSelectedInformation() throws IOException {
    String selectedUser = selectedUser();
    GetIDDataAccess getIDdataAccess = new GetIDDataAccess(selectedUser);
    GetIDViewModel getIDviewModel = new GetIDViewModel(0, 0);
    GetIDPresenter getIDpresenter = new GetIDPresenter(getIDviewModel);
    GetIDInteractor getIDinteractor = new GetIDInteractor(getIDdataAccess, getIDpresenter);
    GetIDController getIDcontroller = new GetIDController(getIDinteractor);
    getIDcontroller.execute(selectedUser);
    return getIDviewModel;
  }

  public int getSelectedAccountID() throws IOException {
    GetIDViewModel getIDViewModel = this.getSelectedInformation();
    int accountID = getIDViewModel.getAccountID();
    return accountID;
  }

  public int getSelectedProfileID() throws IOException {
    GetIDViewModel getIDViewModel = this.getSelectedInformation();
    int profileID = getIDViewModel.getProfileID();
    return profileID;
  }

  public String getDefaultCurrency() throws IOException {
    int profileID = this.getSelectedProfileID();
    int accountID = this.getSelectedAccountID();

    ViewCurrencyDataAccess currencyDataAccess = new ViewCurrencyDataAccess(profileID, accountID);
    ViewCurrencyViewModel currencyViewModel = new ViewCurrencyViewModel("NaN");
    ViewCurrencyPresenter currencyPresenter = new ViewCurrencyPresenter(currencyViewModel);
    ViewCurrencyInteractor currencyInteractor = new ViewCurrencyInteractor(currencyDataAccess, currencyPresenter);
    ViewCurrencyController currencyController = new ViewCurrencyController(currencyInteractor);

    currencyController.execute(profileID, accountID);
    String defaultCurrency = currencyViewModel.getDefaultCurrency();
    return defaultCurrency;
  }

  public synchronized String[] getCurrencyList() throws IOException {
    if (cachedCurrencyList == null) {
      CurrencyListDataAccess currencyData = new CurrencyListDataAccess("data/Currencies.json");
      cachedCurrencyList = currencyData.getCurrencyList("data/Currencies.json");
    }
    return cachedCurrencyList.clone();
  }

  public synchronized String getSymbol(String currencyCode) throws IOException {
    if (cachedCurrencySymbols == null) {
      cachedCurrencySymbols = new CurrencySymbolDataAccess("data/Currencies.json");
    }
    return cachedCurrencySymbols.getSymbol("data/Currencies.json", currencyCode);
  }

  public static float getCADExchangeRate(String fromCurrency, LocalDate date)
      throws IOException, InterruptedException {
    return new BankOfCanadaDataAccess(fromCurrency, date)
        .getCadPerUnit(fromCurrency, date).floatValue();
  }

  public static float generalizedExchange(String fromCurrency, String toCurrency, LocalDate date)
      throws IOException, InterruptedException {
    if (fromCurrency.equals(toCurrency)) return 1.0F;
    float fromRate = getCADExchangeRate(fromCurrency, date);
    float toRate = getCADExchangeRate(toCurrency, date);
    return fromRate / toRate;
  }

  public static float getConvertedBalance(float balance, String fromCurrency,
      String toCurrency, LocalDate date) throws IOException, InterruptedException {
    float exchangeRate = generalizedExchange(fromCurrency, toCurrency, date);
    return BigDecimal.valueOf(balance)
        .multiply(BigDecimal.valueOf(exchangeRate))
        .setScale(2, java.math.RoundingMode.HALF_UP)
        .floatValue();
  }

  public void updateCurrency(String currencyCode) throws IOException {
    int profileID = getSelectedProfileID();
    int accountID = getSelectedAccountID();
    String source = "data/Profiles.json";
    CurrencyWriterDataAccess writerDataAccess = new CurrencyWriterDataAccess(profileID, accountID, source, currencyCode);
    CurrencyWriterViewModel writerViewModel = new CurrencyWriterViewModel(profileID, accountID, currencyCode);
    CurrencyWriterPresenter writerPresenter = new CurrencyWriterPresenter(writerViewModel);
    CurrencyWriterInteractor writerInteractor = new CurrencyWriterInteractor(writerDataAccess, writerPresenter);
    CurrencyWriterController writerController = new CurrencyWriterController(writerInteractor);
    writerController.execute(profileID, accountID, source, currencyCode);
  }

  public float getTotalBalance(ArrayList<Float> balanceList) throws IOException {
    CurrencyCalculatorDataAccess calculatorDataAccess = new CurrencyCalculatorDataAccess(balanceList);
    CurrencyCalculatorViewModel calculatorViewModel = new CurrencyCalculatorViewModel(0.0f, balanceList);
    CurrencyCalculatorPresenter calculatorPresenter = new CurrencyCalculatorPresenter( calculatorViewModel);
    CurrencyCalculatorInteractor calculatorInteractor = new CurrencyCalculatorInteractor(calculatorDataAccess, calculatorPresenter);
    CurrencyCalculatorController calculatorController = new CurrencyCalculatorController(calculatorInteractor);
    calculatorController.execute(balanceList);
    return calculatorViewModel.getTotalBalance();
  }
}

