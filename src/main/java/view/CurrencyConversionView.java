package view;

import interface_adapter.currency_conversion.CurrencyConversionController;
import interface_adapter.currency_conversion.CurrencyConversionViewModel;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class CurrencyConversionView extends JPanel
        implements PropertyChangeListener {

    private final CurrencyConversionController controller;
    private final CurrencyConversionViewModel viewModel;

    private final JTextField amountField = new JTextField(12);
    private final JComboBox<String> currencyBox =
            new JComboBox<>(new String[]{"USD", "JPY", "EUR", "GBP", "CNY"});

    private final JLabel resultLabel = new JLabel("Converted amount:");
    private final JLabel errorLabel = new JLabel("");

    public CurrencyConversionView
            (CurrencyConversionController controller,
             CurrencyConversionViewModel viewModel) {

        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new GridLayout(5,2,10,10));

        add(new JLabel("Amount (CAD):"));
        add(amountField);

        add(new JLabel("Convert to"));
        add(currencyBox);

        JButton convertButton = new JButton("Convert");
        add(convertButton);

        add(new JLabel(""));
        add(resultLabel);
        add(errorLabel);

        convertButton.addActionListener(event ->convertCurrency());
        viewModel.addPropertyChangeListener(this);
    }

    private void convertCurrency() {
        try {
            double amount = Double.parseDouble(amountField.getText());

            String targetCurrency =
                    (String) currencyBox.getSelectedItem();

            controller.execute(amount, "CAD", targetCurrency);

        } catch (NumberFormatException e) {
            errorLabel.setText("Please enter a valid amount.");
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        resultLabel.setText(
                "Converted amount: " + viewModel.getResult()
        );

        errorLabel.setText(viewModel.getError());
    }
}
