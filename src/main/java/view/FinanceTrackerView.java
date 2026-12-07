package view;

import entity.AccountType;
import entity.Transaction;
import entity.TransactionType;
import interface_adapter.transactions.TransactionDashboardController;
import interface_adapter.transactions.TransactionDashboardViewModel;
import interface_adapter.change_currency.ChangeCurrencyController;
import interface_adapter.change_currency.ChangeCurrencyViewModel;
import interface_adapter.upload_receipt.ReceiptScanController;
import interface_adapter.upload_receipt.ReceiptScanViewModel;
import app.CreateAccountApp;
import interface_adapter.create_account.CreateAccountViewModel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.io.File;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Set;

/** Swing-only presentation. It renders View Model state and forwards user actions to the Controller. */
public final class FinanceTrackerView extends JFrame {
  private final TransactionDashboardController controller;
  private final TransactionDashboardViewModel viewModel;
  private final JComboBox<String> accounts = new JComboBox<>();
  private final DefaultListModel<Transaction> incomeRows = new DefaultListModel<>();
  private final DefaultListModel<Transaction> expenseRows = new DefaultListModel<>();
  private final JList<Transaction> incomeList = new JList<>(incomeRows);
  private final JList<Transaction> expenseList = new JList<>(expenseRows);
  private final JLabel incomeTotal = new JLabel();
  private final JLabel expenseTotal = new JLabel();
  private final JLabel balance = new JLabel();
  private final JLabel accountTypeLabel = new JLabel("Type: —");
  private final JLabel interestRateLabel = new JLabel("Interest Rate:");
  private boolean updatingAccounts;
  private final int userProfileId;
  private final String profileName;
  private final ChangeCurrencyController currencyController;
  private final ChangeCurrencyViewModel currencyViewModel;
  private final Runnable onLogout;
  // Identity keys avoid collisions when different accounts reuse transaction IDs.
  private final Map<Transaction, String> transactionDisplayText = new IdentityHashMap<>();
  private SwingWorker<ArrayList<Object>, Void> currencyDisplayWorker;
  private final JButton accrueInterest = new JButton("Accrue Interest");
  private BigDecimal convertedBalance = BigDecimal.ZERO;
  // For uploading receipts
  private final ReceiptScanController receiptScanController;
  private final ReceiptScanViewModel receiptScanViewModel;

  public FinanceTrackerView(TransactionDashboardController controller,
                            TransactionDashboardViewModel viewModel, int userProfileId,
                            String profileName, ChangeCurrencyController currencyController,
                            ChangeCurrencyViewModel currencyViewModel,
                            ReceiptScanController receiptScanController,
                            ReceiptScanViewModel receiptScanViewModel,
                            Runnable onLogout) {
    this.controller = controller;
    this.viewModel = viewModel;
    this.userProfileId = userProfileId;
    this.profileName = profileName;
    this.currencyController = currencyController;
    this.currencyViewModel = currencyViewModel;
    this.receiptScanController = receiptScanController;
    this.receiptScanViewModel = receiptScanViewModel;
    this.onLogout = onLogout;
    buildWindow();
    controller.loadAccounts(userProfileId);
    try {
      refresh();
      if (accounts.getItemCount() > 0) accounts.setSelectedIndex(0);
    } catch (IOException | InterruptedException exception) {
      if (exception instanceof InterruptedException) Thread.currentThread().interrupt();
      throw new RuntimeException(exception);
    }
    if (viewModel.isError()) showMessage();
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
    accounts.addActionListener(event -> {
      if (!updatingAccounts) {
        try {
          loadSelectedAccount();
          AccountType type = viewModel.getAccountSummary().getAccountType();
          if (type.equals(AccountType.SAVINGS)) {
            accrueInterest.setVisible(true);
          } else {
            accrueInterest.setVisible(false);
          }
        } catch (IOException e) {
          throw new RuntimeException(e);
        } catch (InterruptedException e) {
          throw new RuntimeException(e);
        }
      }
    });
    actions.add(new JLabel("Account:"));
    actions.add(accounts);
    accountTypeLabel.setForeground(new Color(85, 95, 110));

    JPanel accountInfo = new JPanel();
    accountInfo.setOpaque(false);
    accountInfo.setLayout(new BoxLayout(accountInfo, BoxLayout.Y_AXIS));

    accountInfo.add(accountTypeLabel);
    accountInfo.add(interestRateLabel);

    actions.add(accountInfo);

    interestRateLabel.setVisible(false);
    JButton addAccount = new JButton("Add Account");
    addAccount.addActionListener(event -> showCreateAccountDialog());
    actions.add(addAccount);
    JButton add = new JButton("Add Transaction");
    add.addActionListener(event -> {
      try {
        showAddDialog();
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    });
    actions.add(add);
    accrueInterest.setVisible(false);
    actions.add(accrueInterest);
    accrueInterest.addActionListener(event -> {
      try {
        accrueInterestActivate(userProfileId, selectedAccount(), viewModel.getAccountSummary().getInterestRate(), this.convertedBalance, getDefaultCurrency());
      } catch (IOException e) {
        throw new RuntimeException(e);
      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }
    });
        // JOptionPane.showMessageDialog(this,
           // "Accrue Interest is a placeholder for now. The team can implement this feature later.",
            // "Coming Soon", JOptionPane.INFORMATION_MESSAGE));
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

    // addPlaceholderButton(actions, "Change Currency");

    addPlaceholderButton(actions, "Upload Receipt");

    JButton logout = new JButton("Log Out");
    logout.addActionListener(event -> logOut());
    actions.add(logout);
    top.add(titles, BorderLayout.WEST);
    top.add(actions, BorderLayout.SOUTH);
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

  private void accrueInterestActivate(int profileID, String selectedAccount, BigDecimal interestRate, BigDecimal balance, String currency) throws IOException, InterruptedException {
    if (balance.multiply(interestRate).compareTo(BigDecimal.ZERO) <= 0) {
      showError("No transaction created, either interest rate is zero or balance is negative!");
      return;
    } else {
      controller.addTransaction(profileID, selectedAccount, TransactionType.INCOME, balance.multiply(interestRate).abs()
          .divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP), "Interest Income",LocalDate.now().withDayOfMonth(1).minusDays(1), currency);
      refresh();
      showMessage();
    }
  }

  private void logOut() {
    int choice = JOptionPane.showConfirmDialog(this,
        "Are you sure you want to log out?", "Log Out",
        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
    if (choice != JOptionPane.YES_OPTION) return;

    // Stop any pending display-only work before leaving this user's dashboard.
    if (currencyDisplayWorker != null) currencyDisplayWorker.cancel(true);
    dispose();
    SwingUtilities.invokeLater(onLogout);
  }

  private void showCreateAccountDialog() {
    String[] currencies = getCurrencyList();
    if (currencies.length == 0) {
      showError("The currency list is unavailable. Please try again.");
      return;
    }
    CreateAccountViewModel result = CreateAccountApp.open(this, userProfileId, currencies);
    if (!result.isSuccessful()) return;
    controller.loadAccounts(userProfileId);
    try {
      refresh();
      accounts.setSelectedItem(profileName + " — " + result.getAccountName());
    } catch (IOException | InterruptedException exception) {
      if (exception instanceof InterruptedException) Thread.currentThread().interrupt();
      showError("The account was created, but the dashboard could not refresh: " + exception.getMessage());
    }
  }

  private void showCurrencyDialog() throws IOException, InterruptedException {
    if (accounts.getSelectedItem() == null) {
      showError("Create or select an account first.");
      return;
    }
    String defaultCurrency = getDefaultCurrency();
    JComboBox<String> currencies = new JComboBox<>(getCurrencyList());
    currencies.setSelectedItem(defaultCurrency);

    int choice = JOptionPane.showConfirmDialog(this,
        new Object[]{"Choose the account's default currency:", currencies},
        "Change Currency", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (choice != JOptionPane.OK_OPTION) return;

    Object selectedCurrency = currencies.getSelectedItem();
    if (selectedCurrency == null) return;
    String currencyCode = selectedCurrency.toString();
    if (currencyCode.equals(defaultCurrency)) return;

    currencyController.updateAccountCurrency(userProfileId, selectedAccount(), currencyCode);
    if (currencyViewModel.isError()) {
      showError(currencyViewModel.getMessage());
      return;
    }
    loadSelectedAccount();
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

    Object selected = accounts.getSelectedItem();
    if (selected == null) {
      incomeTotal.setText("Income: —");
      expenseTotal.setText("Expenses: —");
      balance.setText("Balance: —");
      accountTypeLabel.setText("Type: —");
      incomeList.repaint();
      expenseList.repaint();
      return;
    }

    final String selectedAccountLabel = selected.toString();
    final List<Transaction> transactions = new ArrayList<>();
    transactions.addAll(viewModel.getIncome());
    transactions.addAll(viewModel.getExpenses());

    currencyDisplayWorker = new SwingWorker<ArrayList<Object>, Void>() {
      @Override
      protected ArrayList<Object> doInBackground() throws Exception {
        ArrayList<Object> labelTotals = new ArrayList<>();
        Map<Transaction, String> labels = new IdentityHashMap<>();
        String displayCurrency = getDefaultCurrencyFor(selectedAccountLabel);

        if (transactions.isEmpty()) {
          labelTotals.add(labels);
          labelTotals.add(BigDecimal.ZERO);
          labelTotals.add(BigDecimal.ZERO);
          return labelTotals;
        }

        // Fetch one observation range per distinct currency, not two HTTP
        // requests for every transaction. Bank of Canada rates are daily.
        LocalDate startDate = transactions.stream().map(Transaction::getDate)
            .min(LocalDate::compareTo)
            .orElseThrow(IllegalStateException::new)
            .minusDays(7);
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
          if (isCancelled()) return labelTotals;
          if ("CAD".equals(currency)) continue;
          // currencyController.loadExchangeRates(currency, startDate, endDate);

          currencyController.loadExchangeRates(currency, startDate, endDate);

          if (currencyViewModel.isError()) {
            continue;
          }

          ratesByCurrency.put(currency, currencyViewModel.getExchangeRates());

          if (currencyViewModel.isError()) continue;
          ratesByCurrency.put(currency, currencyViewModel.getExchangeRates());
        }

        BigDecimal allIncome = BigDecimal.ZERO;
        BigDecimal allExpenses = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
          if (isCancelled()) return labelTotals;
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
                  ? BigDecimal.ONE : getRateForDate(ratesByCurrency.get(sourceCurrency), transaction.getDate());
              BigDecimal targetCadRate = "CAD".equals(displayCurrency)
                  ? BigDecimal.ONE : getRateForDate(ratesByCurrency.get(displayCurrency), transaction.getDate());
              converted = transaction.getAmount()
                  .multiply(sourceCadRate)
                  .divide(targetCadRate, 10, java.math.RoundingMode.HALF_UP)
                  .setScale(2, java.math.RoundingMode.HALF_UP);
            }
            if (transaction.getType() == TransactionType.EXPENSE) {
              allExpenses = allExpenses.add(converted);
            } else {
              allIncome = allIncome.add(converted);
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
        labelTotals.add(labels);
        labelTotals.add(allIncome);
        labelTotals.add(allExpenses);
        return labelTotals;
      }

      @Override
      protected void done() {
        if (isCancelled()) return;
        try {
          transactionDisplayText.clear();
          ArrayList<Object> results = get();
          BigDecimal allExpenses = (BigDecimal) results.get(2);
          BigDecimal allIncome = (BigDecimal) results.get(1);
          transactionDisplayText.putAll((Map<? extends Transaction, ? extends String>) results.get(0));

          String defaultCurrency = getDefaultCurrency();
          String currencySymbol = getSymbol(defaultCurrency);
          incomeTotal.setText("Income: " + currencySymbol + allIncome.toPlainString());
          expenseTotal.setText("Expenses: " + currencySymbol + allExpenses.toPlainString());
          use_case.transactions.AccountSummaryData summary = viewModel.getAccountSummary();
          if (summary != null) {
            String typeName = summary.getAccountType().name().toLowerCase().replace('_', ' ');
            typeName = Character.toUpperCase(typeName.charAt(0)) + typeName.substring(1);
            accountTypeLabel.setText("Type: " + typeName);
            interestRateLabel.setText("Interest Rate: " + summary.getInterestRate().multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP) + "%");
            interestRateLabel.setVisible(false);

            if (viewModel.getAccountSummary().getAccountType().equals(AccountType.SAVINGS)) {
              interestRateLabel.setVisible(true);
            } else {
              interestRateLabel.setVisible(false);
            }

            balance.setText("Balance: " + getSymbol(summary.getCurrency()) + allIncome.subtract(allExpenses).toPlainString());
            FinanceTrackerView.this.convertedBalance = allIncome.subtract(allExpenses);
          } else {
            accountTypeLabel.setText("Type: —");
            balance.setText("Balance: —");
          }

          incomeList.repaint();
          expenseList.repaint();
        } catch (Exception ignored) {
          // Keep the original transaction values visible if conversion fails.
          use_case.transactions.AccountSummaryData summary = viewModel.getAccountSummary();
          if (summary != null) {
            String typeName = summary.getAccountType().name().toLowerCase().replace('_', ' ');
            typeName = Character.toUpperCase(typeName.charAt(0)) + typeName.substring(1);
            accountTypeLabel.setText("Type: " + typeName);
            balance.setText("Balance: " + summary.getCurrency() + " " + summary.getBalance().toPlainString());
          }
          incomeList.repaint();
          expenseList.repaint();
        }
      }
    };
    currencyDisplayWorker.execute();
  }

  private String getDefaultCurrencyFor(String selectedAccountLabel) throws IOException {
    currencyController.loadAccountCurrency(userProfileId, selectedAccountLabel);
    if (currencyViewModel.isError()) {
      throw new IOException(currencyViewModel.getMessage());
    }
    return currencyViewModel.getAccountCurrency();
  }

  private void loadSelectedAccount() throws IOException, InterruptedException {
    Object selected = accounts.getSelectedItem();
    if (selected == null) return;
    controller.loadAccount(userProfileId, selected.toString());
    refresh();
    if (viewModel.isError()) showMessage();
  }


  private void showAddDialog() throws IOException {
    if (accounts.getSelectedItem() == null) {
      showError("Create or select an account first.");
      return;
    }

    JComboBox<String> type = new JComboBox<>(new String[]{"Income", "Expense"});
    JTextField amount = new JTextField();
    JTextField description = new JTextField();
    JTextField date = new JTextField(LocalDate.now().toString());

    JComboBox<String> currencies = new JComboBox<>(this.getCurrencyList());
    currencies.setSelectedItem(this.getDefaultCurrency());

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
    form.add(currencies);

    JButton scanReceipt = new JButton("Scan Receipt");

    form.add(new JLabel("Receipt:"));
    form.add(scanReceipt);

    scanReceipt.addActionListener(event -> {
      JFileChooser fileChooser = new JFileChooser();
      fileChooser.setDialogTitle("Select Receipt Image");

      int result = fileChooser.showOpenDialog(this);

      if (result != JFileChooser.APPROVE_OPTION) {
        return;
      }

      File selectedFile = fileChooser.getSelectedFile();
      String fileName = selectedFile.getName().toLowerCase();

      String mimeType;

      if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
        mimeType = "image/jpeg";
      } else if (fileName.endsWith(".png")) {
        mimeType = "image/png";
      } else {
        showError("Please select a JPG or PNG image.");
        return;
      }

      scanReceipt.setEnabled(false);
      scanReceipt.setText("Scanning...");

      new SwingWorker<Void, Void>() {

        @Override
        protected Void doInBackground() throws Exception {
          byte[] imageBytes = Files.readAllBytes(selectedFile.toPath());

          receiptScanController.execute(imageBytes, mimeType);

          return null;
        }

        @Override
        protected void done() {
          scanReceipt.setEnabled(true);
          scanReceipt.setText("Scan Receipt");

          try {
            get();

            if (receiptScanViewModel.isError()) {
              showError(receiptScanViewModel.getMessage());
              return;
            }

            if (receiptScanViewModel.getTotal() != null) {
              amount.setText(
                      receiptScanViewModel.getTotal().toPlainString()
              );
            }

            if (receiptScanViewModel.getMerchant() != null) {
              description.setText(
                      receiptScanViewModel.getMerchant()
              );
            }

            if (receiptScanViewModel.getDate() != null) {
              date.setText(
                      receiptScanViewModel.getDate().toString()
              );
            }

            if (receiptScanViewModel.getCurrency() != null) {
              currencies.setSelectedItem(
                      receiptScanViewModel.getCurrency()
              );
            }

            JOptionPane.showMessageDialog(
                    FinanceTrackerView.this,
                    "Receipt scanned. Please review the extracted information.",
                    "Receipt Scanned",
                    JOptionPane.INFORMATION_MESSAGE
            );

          } catch (Exception exception) {
            showError("Receipt scanning failed: " +
                    exception.getMessage());
          }
        }

      }.execute();
    });

    int choice = JOptionPane.showConfirmDialog(
            this,
            form,
            "Add Transaction",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
    );

    if (choice != JOptionPane.OK_OPTION) {
      return;
    }

    try {
      TransactionType transactionType = type.getSelectedIndex() == 0
              ? TransactionType.INCOME : TransactionType.EXPENSE;

      String selectedCurrency = currencies.getSelectedItem().toString();

      controller.addTransaction(
              userProfileId,
              selectedAccount(),
              transactionType,
              new BigDecimal(amount.getText().trim()),
              description.getText().trim(),
              LocalDate.parse(date.getText().trim()),
              selectedCurrency
      );

      refresh();
      showMessage();

    } catch (NumberFormatException exception) {
      showError("Enter a valid amount.");
    } catch (RuntimeException exception) {
      showError(exception.getMessage());
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new RuntimeException(exception);
    }
  }


  private void deleteSelected(TransactionType type, JList<Transaction> list) throws IOException, InterruptedException {
    if (accounts.getSelectedItem() == null) {
      showError("Select an account first.");
      return;
    }
    Transaction selected = list.getSelectedValue();
    if (selected == null) {
      showError("Select a transaction first.");
      return;
    }
    int answer = JOptionPane.showConfirmDialog(this,
        "Delete " + selected.getDescription() + "?", "Confirm deletion",
        JOptionPane.YES_NO_OPTION);
    if (answer != JOptionPane.YES_OPTION) return;
    controller.deleteTransaction(userProfileId, selectedAccount(), type, selected.getId());
    refresh();
    showMessage();
  }

  private String selectedAccount() {
    Object selected = accounts.getSelectedItem();
    if (selected == null) throw new IllegalStateException("Select an account first.");
    return selected.toString();
  }

  private void refresh() throws IOException, InterruptedException {
    String selected = (String) accounts.getSelectedItem();
    updatingAccounts = true;
    accounts.removeAllItems();
    for (String account : viewModel.getAccounts()) accounts.addItem(account);
    if (selected != null) accounts.setSelectedItem(selected);
    updatingAccounts = false;

    incomeRows.clear();
    for (Transaction transaction : viewModel.getIncome()) incomeRows.addElement(transaction);
    expenseRows.clear();
    for (Transaction transaction : viewModel.getExpenses()) expenseRows.addElement(transaction);

    // incomeTotal.setText("Income: $" + viewModel.getTotalIncome().toPlainString());

    // expenseTotal.setText("Expenses: $" + viewModel.getTotalExpenses().toPlainString());

    // balance.setText("Balance: $" + viewModel.getBalance().toPlainString());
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

  private BigDecimal getRateForDate(
      NavigableMap<LocalDate, BigDecimal> rates, LocalDate date) throws IOException {
    if (rates == null) throw new IOException("Exchange-rate data is unavailable.");
    Map.Entry<LocalDate, BigDecimal> observation = rates.floorEntry(date);
    if (observation == null) throw new IOException("No exchange-rate observation is available for " + date);
    return observation.getValue();
  }

  private String getDefaultCurrency() throws IOException {
    return getDefaultCurrencyFor(selectedAccount());
  }

  private String[] getCurrencyList() {
    currencyController.loadCurrencyCodes();
    if (currencyViewModel.isError()) {
      showError(currencyViewModel.getMessage());
      return new String[0];
    }
    return currencyViewModel.getCurrencyCodes();
  }

  private String getSymbol(String currencyCode) {
    currencyController.loadSymbol(currencyCode);
    return currencyViewModel.isError() ? "" : currencyViewModel.getSymbol();
  }

}

