package view;

import interface_adapter.currency_conversion.CurrencyConversionController;
import interface_adapter.currency_conversion.CurrencyConversionViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class CurrencyConversionView extends JPanel implements PropertyChangeListener {

    private final CurrencyConversionController controller;
    private final CurrencyConversionViewModel viewModel;

    private final JTextField amountField = new JTextField(12);

    private final JComboBox<String> currencyBox = new JComboBox<>(
            new String[]{"USD", "JPY", "EUR", "GBP", "CNY"}
    );

    private final JLabel resultLabel = new JLabel("Converted amount: ");
    private final JLabel errorLabel = new JLabel(" ");

    public CurrencyConversionView(CurrencyConversionController controller,
                                  CurrencyConversionViewModel viewModel) {
        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 25, 20, 25));

        // ===== Title =====
        JLabel titleLabel = new JLabel("Currency Conversion");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        // ===== Main content panel =====
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        Font labelFont = new Font("SansSerif", Font.PLAIN, 18);
        Font inputFont = new Font("SansSerif", Font.PLAIN, 18);
        Font resultFont = new Font("SansSerif", Font.BOLD, 18);

        // Row 1: Amount
        JPanel amountPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JLabel amountLabel = new JLabel("Amount (CAD):");
        amountLabel.setFont(labelFont);
        amountField.setFont(inputFont);
        amountField.setPreferredSize(new Dimension(220, 35));
        amountField.setHorizontalAlignment(JTextField.RIGHT);

        amountPanel.add(amountLabel);
        amountPanel.add(amountField);

        // Row 2: Convert to
        JPanel currencyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JLabel convertLabel = new JLabel("Convert to:");
        convertLabel.setFont(labelFont);
        currencyBox.setFont(inputFont);
        currencyBox.setPreferredSize(new Dimension(120, 35));

        currencyPanel.add(convertLabel);
        currencyPanel.add(currencyBox);

        // Row 3: Button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        JButton convertButton = new JButton("Convert");
        convertButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        convertButton.setPreferredSize(new Dimension(160, 45));
        convertButton.setBackground(new Color(70, 130, 180));
        convertButton.setForeground(Color.BLUE);
        convertButton.setFocusPainted(false);
        buttonPanel.add(convertButton);

        // Row 4: Result
        JPanel resultPanel = new JPanel();
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        resultPanel.setBorder(new EmptyBorder(15, 10, 0, 10));

        resultLabel.setFont(resultFont);
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        errorLabel.setForeground(Color.RED);
        resultLabel.setForeground(new Color(20, 20, 20));

        resultPanel.add(resultLabel);
        resultPanel.add(Box.createVerticalStrut(10));
        resultPanel.add(errorLabel);

        // Add all panels
        contentPanel.add(amountPanel);
        contentPanel.add(currencyPanel);
        contentPanel.add(buttonPanel);
        contentPanel.add(resultPanel);

        add(contentPanel, BorderLayout.CENTER);

        // Button action
        convertButton.addActionListener(event -> convertCurrency());

        // Listen to ViewModel
        viewModel.addPropertyChangeListener(this);
    }

    private void convertCurrency() {
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            String targetCurrency = (String) currencyBox.getSelectedItem();

            controller.execute(amount, "CAD", targetCurrency);
        } catch (NumberFormatException e) {
            resultLabel.setText("Converted amount: ");
            errorLabel.setText("Please enter a valid amount.");
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (viewModel.getResult() == null || viewModel.getResult().isEmpty()) {
            resultLabel.setText("Converted amount: ");
        } else {
            resultLabel.setText("Converted amount: " + viewModel.getResult());
        }

        errorLabel.setText(viewModel.getError());
    }
}
