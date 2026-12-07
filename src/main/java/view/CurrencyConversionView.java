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
    private static final Color PURPLE = RoamlyStyle.ACCENT;
    private static final Color BACKGROUND = RoamlyStyle.BACKGROUND;
    private static final Color TEXT_COLOR = RoamlyStyle.INK;

    private static final Color MUTED = RoamlyStyle.MUTED;
    private static final Color SOFT_PURPLE = new Color(241, 237, 251);

    private final JTextField amountField = new JTextField(12);
    private final JButton convertButton = new JButton("Convert");
    private final JComboBox<String> currencyBox = new JComboBox<>(
            new String[]{"USD", "JPY", "EUR", "GBP", "CNY"}
    );
    private final JLabel resultLabel = new JLabel("—");
    private final JLabel exchangeRateLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");

    public CurrencyConversionView(CurrencyConversionController controller,
                                  CurrencyConversionViewModel viewModel) {
        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout(0, 20));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // ===== Title =====
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Currency Converter");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(
            "Make every currency feel familiar, wherever you go.");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitleLabel.setForeground(MUTED);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(subtitleLabel);

        add(headerPanel, BorderLayout.NORTH);

        // ===== Main content panel =====
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        Font labelFont = new Font("SansSerif", Font.PLAIN, 18);
        Font inputFont = new Font("SansSerif", Font.PLAIN, 18);
        Font resultFont = new Font("SansSerif", Font.BOLD, 18);

        // Row 1: Amount
        JPanel amountPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        JLabel amountLabel = new JLabel("Amount (CAD):");
        amountLabel.setFont(labelFont);
        amountField.setFont(inputFont);
        amountField.setPreferredSize(new Dimension(240, 42));
        amountField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 223, 235)),
            new EmptyBorder(5, 12, 5, 12)
        ));
        amountField.setHorizontalAlignment(JTextField.RIGHT);

        amountPanel.add(amountLabel);
        amountPanel.add(amountField);

        // Row 2: Convert to
        JPanel currencyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JLabel convertLabel = new JLabel("Convert to:");
        convertLabel.setFont(labelFont);
        currencyBox.setFont(inputFont);
        currencyBox.setPreferredSize(new Dimension(160, 42));

        currencyPanel.add(convertLabel);
        currencyPanel.add(currencyBox);

        // Row 3: Button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        convertButton.setFont(new Font("SansSerif", Font.BOLD, 18));
        convertButton.setPreferredSize(new Dimension(240, 46));
        convertButton.setBackground(PURPLE);
        convertButton.setForeground(Color.WHITE);
        convertButton.setOpaque(true);
        convertButton.setBorderPainted(false);
        convertButton.setFocusPainted(false);
        buttonPanel.add(convertButton);

        // Row 4: Result
        JPanel resultPanel = new JPanel();
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        resultPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        resultLabel.setForeground(new Color(105, 91, 190));
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        errorLabel.setForeground(Color.RED);

        JLabel convertedTitle = new JLabel("Converted Amount");
        convertedTitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        convertedTitle.setForeground(Color.GRAY);
        convertedTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        resultPanel.add(convertedTitle);
        resultPanel.add(Box.createVerticalStrut(12));
        resultPanel.add(resultLabel);
        resultPanel.add(Box.createVerticalStrut(25));

        JLabel rateTitle = new JLabel("Exchange Rate");
        rateTitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        rateTitle.setForeground(Color.GRAY);
        rateTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        exchangeRateLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 16));
        exchangeRateLabel.setForeground(new Color(92, 99, 118));
        exchangeRateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        resultPanel.add(rateTitle);
        resultPanel.add(Box.createVerticalStrut(10));
        resultPanel.add(exchangeRateLabel);
        resultPanel.add(Box.createVerticalStrut(10));
        resultPanel.add(errorLabel);


        // Left card: Exchange.
        JPanel exchangeCard = new JPanel(new BorderLayout(0, 15));
        exchangeCard.setBackground(Color.WHITE);
        exchangeCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 228, 238)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel exchangeTitle = new JLabel("⇄  Currency Exchange");
        exchangeTitle.setFont(
                new Font("SansSerif", Font.BOLD, 20));
        exchangeTitle.setForeground(PURPLE);
        exchangeTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        amountPanel.setOpaque(false);
        currencyPanel.setOpaque(false);
        buttonPanel.setOpaque(false);


        // Arrange the exchange controls.
        JPanel formPanel = new JPanel();
        formPanel.setLayout(
                new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);

        amountPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        currencyPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        formPanel.add(amountPanel);
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(currencyPanel);
        formPanel.add(Box.createVerticalStrut(28));
        formPanel.add(buttonPanel);

        // Keep the controls near the top.
        JPanel exchangeContent = new JPanel(
                new BorderLayout());
        exchangeContent.setOpaque(false);
        exchangeContent.add(formPanel, BorderLayout.NORTH);
        exchangeCard.add(exchangeTitle, BorderLayout.NORTH);
        exchangeCard.add(exchangeContent, BorderLayout.CENTER);

        // Right card: Result.
        JPanel resultCard = new JPanel(new BorderLayout(0, 20));
        resultCard.setBackground(Color.WHITE);
        resultCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 228, 238)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel resultTitle = new JLabel("Your Conversion");
        resultTitle.setFont(
                new Font("SansSerif", Font.BOLD, 20));
        resultTitle.setForeground(PURPLE);

        // Result heading
        resultCard.add(resultTitle, BorderLayout.NORTH);

// Lavender result highlight
        JPanel resultHighlight = new JPanel(new BorderLayout());
        resultHighlight.setBackground(new Color(241, 237, 252));
        resultHighlight.setBorder(
            BorderFactory.createEmptyBorder(22, 26, 22, 26)
        );

// Keep the existing conversion result components
        resultPanel.setOpaque(false);
        resultHighlight.add(resultPanel, BorderLayout.CENTER);

// Keep the highlight at the top of the result card
        JPanel resultContainer = new JPanel(new BorderLayout());
        resultContainer.setOpaque(false);
        resultContainer.setBorder(
            BorderFactory.createEmptyBorder(24, 0, 0, 0)
        );

        resultContainer.add(resultHighlight, BorderLayout.NORTH);
        resultCard.add(resultContainer, BorderLayout.CENTER);

        // Combine both cards.
        contentPanel.add(exchangeCard);
        contentPanel.add(resultCard);

        add(contentPanel, BorderLayout.CENTER);

        // Button action
        convertButton.addActionListener(event -> convertCurrency());

        // Listen to ViewModel
        viewModel.addPropertyChangeListener(this);
    }


    private void convertCurrency() {

        final double amount;

        try {
            amount = Double.parseDouble(
                    amountField.getText().trim());

        } catch (NumberFormatException e) {
            resultLabel.setText("—");
            exchangeRateLabel.setText("");
            errorLabel.setText("Please enter a valid amount.");
            return;
        }

        String targetCurrency =
                (String) currencyBox.getSelectedItem();

        convertButton.setEnabled(false);
        convertButton.setText("Loading...");
        errorLabel.setText("");

        SwingWorker<Void, Void> worker =
                new SwingWorker<Void, Void>() {

                    @Override
                    protected Void doInBackground() {

                        controller.execute(
                                amount,
                                "CAD",
                                targetCurrency
                        );

                        return null;
                    }

                    @Override
                    protected void done() {

                        try {
                            get();
                        } catch (Exception e) {
                            resultLabel.setText("—");
                            exchangeRateLabel.setText("");
                            errorLabel.setText(
                                    "Unable to complete conversion.");
                        }

                        convertButton.setEnabled(true);
                        convertButton.setText("Convert");
                    }
                };

        worker.execute();
    }



    @Override
    public void propertyChange(PropertyChangeEvent event) {

        String result = viewModel.getResult();
        String error = viewModel.getError();
        String exchangeRate = viewModel.getExchangeRate();

        SwingUtilities.invokeLater(() -> {

            if (result == null || result.isEmpty()) {
                resultLabel.setText("—");
            } else {
                resultLabel.setText(result);
            }

            errorLabel.setText(error);
            exchangeRateLabel.setText(exchangeRate);
        });
    }
}
