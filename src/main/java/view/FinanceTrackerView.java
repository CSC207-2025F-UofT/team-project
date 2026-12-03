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
    setVisible(true);
    this.manager = manager;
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

  private ListCellRenderer<? super Transaction> transactionRenderer() {
    return (list, transaction, index, selected, focus) -> {
      JLabel label = null;
      try {
        label = new JLabel(transaction.getDate() + " | "
            + transaction.getDescription() + " | " + getSymbol(transaction.getCurrency())
            + transaction.getAmount().toPlainString() + " | " + getSymbol(getDefaultCurrency()) + getConvertedBalance(transaction.getAmount().floatValue(), transaction.getCurrency(), getDefaultCurrency(), transaction.getDate())
            );
      } catch (IOException | InterruptedException e) {
        throw new RuntimeException(e);
      }
      label.setOpaque(true);
      label.setBorder(new EmptyBorder(7, 7, 7, 7));
      label.setBackground(selected ? new Color(215, 230, 248) : Color.WHITE);
      return label;
    };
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
    JComboBox<String> currenciesList = new JComboBox<>(this.getCurrencyList());
    currencies.setSelectedItem(currenciesList);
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

    ArrayList<Float> allExpenses = new ArrayList<Float>();
    for (int i = 0; i < viewModel.getExpenses().size(); i++) {
      float nominalValue = viewModel.getExpenses().get(i).getAmount().floatValue();
      String fromCurrency = viewModel.getExpenses().get(i).getCurrency();
      LocalDate date = viewModel.getExpenses().get(i).getDate();
      float convertedValue = getConvertedBalance(nominalValue, fromCurrency, getDefaultCurrency(), date);
      allExpenses.add(convertedValue);
    }

    ArrayList<Float> allIncome = new ArrayList<Float>();
    for (int i = 0; i < viewModel.getIncome().size(); i++) {
      float nominalValue = viewModel.getIncome().get(i).getAmount().floatValue();
      String fromCurrency = viewModel.getIncome().get(i).getCurrency();
      LocalDate date = viewModel.getIncome().get(i).getDate();
      float convertedValue = getConvertedBalance(nominalValue, fromCurrency, getDefaultCurrency(), date);
      allIncome.add(convertedValue);
    }

    incomeTotal.setText("Income: " + getSymbol(getDefaultCurrency()) + getTotalBalance(allIncome));
    expenseTotal.setText("Expenses: " + getSymbol(getDefaultCurrency()) + getTotalBalance(allExpenses));
    float totalBalance = getTotalBalance(allIncome) - getTotalBalance(allExpenses);
    balance.setText("Balance: " + getSymbol(getDefaultCurrency()) + totalBalance);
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

  public String[] getCurrencyList() throws IOException {
    String source = "data/Currencies.json";
    CurrencyListDataAccess currencyListDataAccess = new CurrencyListDataAccess(source);

    String[] defaultCurrencyList = new String[0];
    JSONArray defaultCurrencyJSON = new JSONArray();
    ArrayList<String> defaultCurrencyArray = new ArrayList<>();

    CurrencyListViewModel currencyListViewModel = new CurrencyListViewModel(defaultCurrencyList, defaultCurrencyJSON, defaultCurrencyArray);
    CurrencyListPresenter currencyListPresenter = new CurrencyListPresenter(currencyListViewModel);
    CurrencyListInteractor currencyListInteractor = new CurrencyListInteractor(currencyListDataAccess, currencyListPresenter);
    CurrencyListController currencyListController = new CurrencyListController(currencyListInteractor);
    currencyListController.execute(source);

    String[] currencyList = currencyListViewModel.getCurrencyList(source);
    return currencyList;
  }

  public String getSymbol(String currencyCode) throws IOException {
    String source = "data/Currencies.json";
    CurrencySymbolDataAccess csDataAccess = new CurrencySymbolDataAccess(source);
    CurrencySymbolViewModel csViewModel = new CurrencySymbolViewModel(currencyCode);
    CurrencySymbolPresenter csPresenter = new CurrencySymbolPresenter(csViewModel);
    CurrencySymbolInteractor csInteractor = new CurrencySymbolInteractor(csDataAccess, csPresenter);
    CurrencySymbolController csController = new CurrencySymbolController(csInteractor);
    csController.execute(source, currencyCode);
    return csViewModel.getDefaultSymbol();
  }

  public static float getCADExchangeRate(String fromCurrency, LocalDate date) throws IOException, InterruptedException {
    if (fromCurrency.equals("CAD")) {
      return 1.0F;
    } else {
    BankOfCanadaDataAccess bocDataAccess = new BankOfCanadaDataAccess(fromCurrency, date);
    BankOfCanadaViewModel bocViewModel = new BankOfCanadaViewModel(fromCurrency, date, bocDataAccess.getCadPerUnit(fromCurrency, date));
    BankOfCanadaPresenter bocPresenter = new BankOfCanadaPresenter(bocViewModel);
    BankOfCanadaInteractor bocInteractor = new BankOfCanadaInteractor(bocDataAccess, bocPresenter);
    BankOfCanadaController bocController = new BankOfCanadaController(bocInteractor);
    bocController.execute(fromCurrency, date);
    return bocViewModel.getExchangeRate().floatValue();
  }}

  public static float generalizedExchange(String fromCurrency, String toCurrency, LocalDate date) throws IOException, InterruptedException {
    float fromRate = getCADExchangeRate(fromCurrency, date);
    float toRate = getCADExchangeRate(toCurrency, date);
    return fromRate / toRate;
  }

  public static float getConvertedBalance(float balance, String fromCurrency, String toCurrency, LocalDate date) throws IOException, InterruptedException {
    float exchangeRate = generalizedExchange(fromCurrency, toCurrency, date);
    CurrencyConvertDataAccess convertDataAccess = new CurrencyConvertDataAccess(balance, fromCurrency, toCurrency, exchangeRate);
    CurrencyConvertViewModel convertViewModel = new CurrencyConvertViewModel(convertDataAccess.getConvertedAmount(balance, fromCurrency, toCurrency, exchangeRate));
    CurrencyConvertPresenter convertPresenter = new CurrencyConvertPresenter(convertViewModel);
    CurrencyConvertInteractor convertInteractor = new CurrencyConvertInteractor(convertDataAccess, convertPresenter);
    CurrencyConvertController convertController = new CurrencyConvertController(convertInteractor);
    convertController.execute(balance, fromCurrency, toCurrency, exchangeRate);
    return Math.round(convertViewModel.getUpdatedBalance() * 100f) / 100f;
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

