package app;

import data_access.FrankfurterCurrencyGateway;
import interface_adapter.currency_conversion.CurrencyConversionController;
import interface_adapter.currency_conversion.CurrencyConversionPresenter;
import interface_adapter.currency_conversion.CurrencyConversionViewModel;
import use_case.currency_conversion.CurrencyConversionGateway;
import use_case.currency_conversion.CurrencyConversionInputBoundary;
import use_case.currency_conversion.CurrencyConversionInteractor;
import use_case.currency_conversion.CurrencyConversionOutputBoundary;
import view.CurrencyConversionView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class CurrencyConversionDemo {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // 1. Create the ViewModel
            CurrencyConversionViewModel viewModel =
                    new CurrencyConversionViewModel();

            // 2. Create the Presenter
            CurrencyConversionOutputBoundary presenter =
                    new CurrencyConversionPresenter(viewModel);

            // 3. Create the API Gateway
            CurrencyConversionGateway gateway =
                    new FrankfurterCurrencyGateway();

            // 4. Create the Interactor
            CurrencyConversionInputBoundary interactor =
                    new CurrencyConversionInteractor(
                            gateway, presenter);

            // 5. Create the Controller
            CurrencyConversionController controller =
                    new CurrencyConversionController(interactor);

            // 6. Create the Swing View
            CurrencyConversionView view =
                    new CurrencyConversionView(controller, viewModel);

            // 7. Display the window
            JFrame frame = new JFrame("Currency Conversion");
            frame.setTitle("Currency Conversion");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(view);
            frame.pack();
            frame.setSize(500, 350);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
