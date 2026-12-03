package view;

import entity.AccountType;
import interface_adapter.create_account.CreateAccountController;
import interface_adapter.create_account.CreateAccountViewModel;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Modal Swing view for creating an account under the authenticated profile. */
public final class CreateAccountView extends JDialog {
    private final int userProfileId;
    private final CreateAccountController controller;
    private final CreateAccountViewModel viewModel;
    private final JTextField accountName = new JTextField(18);
    private final JComboBox<String> accountType = new JComboBox<>(new String[]{"Chequing", "Savings", "Cash"});
    private final JTextField initialBalance = new JTextField("0.00", 18);
    private final JComboBox<String> currency;

    public CreateAccountView(Window owner, int userProfileId, String[] currencyCodes,
            CreateAccountController controller, CreateAccountViewModel viewModel) {
        super(owner, "Create Account", Dialog.ModalityType.APPLICATION_MODAL);
        this.userProfileId = userProfileId;
        this.controller = controller;
        this.viewModel = viewModel;
        String[] choices = currencyCodes == null || currencyCodes.length == 0
            ? new String[]{"CAD"} : currencyCodes;
        currency = new JComboBox<>(choices);
        currency.setSelectedItem("CAD");

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(new EmptyBorder(18, 18, 8, 18));
        form.add(new JLabel("Account name:")); form.add(accountName);
        form.add(new JLabel("Account type:")); form.add(accountType);
        form.add(new JLabel("Initial balance:")); form.add(initialBalance);
        form.add(new JLabel("Currency:")); form.add(currency);

        JButton create = new JButton("Create Account");
        JButton cancel = new JButton("Cancel");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBorder(new EmptyBorder(0, 12, 12, 12));
        actions.add(cancel); actions.add(create);
        cancel.addActionListener(event -> dispose());
        create.addActionListener(event -> createAccount());

        add(form, BorderLayout.CENTER); add(actions, BorderLayout.SOUTH);
        pack(); setMinimumSize(new Dimension(390, getHeight())); setLocationRelativeTo(owner);
    }

    private void createAccount() {
        try {
            controller.execute(userProfileId, accountName.getText(), selectedAccountType(),
                initialBalance.getText(), String.valueOf(currency.getSelectedItem()));
            if (viewModel.isSuccessful()) {
                JOptionPane.showMessageDialog(this, viewModel.getMessage(),
                    "Create Account", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else showError(viewModel.getMessage());
        } catch (IllegalArgumentException exception) { showError(exception.getMessage()); }
    }

    private AccountType selectedAccountType() {
        switch (String.valueOf(accountType.getSelectedItem())) {
            case "Chequing": return AccountType.CHEQUING;
            case "Savings": return AccountType.SAVINGS;
            case "Cash": return AccountType.CASH;
            default: throw new IllegalArgumentException("Choose an account type.");
        }
    }
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Create Account", JOptionPane.ERROR_MESSAGE);
    }
}
