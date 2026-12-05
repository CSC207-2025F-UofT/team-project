
package app;

import data_access.OpenMeteoWeatherGateway;
import interface_adapter.weather_forecast.WeatherForecastController;
import interface_adapter.weather_forecast.WeatherForecastPresenter;
import interface_adapter.weather_forecast.WeatherForecastViewModel;
import use_case.weather_forecast.WeatherForecastGateway;
import use_case.weather_forecast.WeatherForecastInputBoundary;
import use_case.weather_forecast.WeatherForecastInteractor;
import use_case.weather_forecast.WeatherForecastOutputBoundary;
import view.WeatherForecastView;

import data_access.FrankfurterCurrencyGateway;
import interface_adapter.currency_conversion.CurrencyConversionController;
import interface_adapter.currency_conversion.CurrencyConversionPresenter;
import interface_adapter.currency_conversion.CurrencyConversionViewModel;
import use_case.currency_conversion.CurrencyConversionGateway;
import use_case.currency_conversion.CurrencyConversionInputBoundary;
import use_case.currency_conversion.CurrencyConversionInteractor;
import use_case.currency_conversion.CurrencyConversionOutputBoundary;
import view.CurrencyConversionView;

import data_access.FileJournalDataAccessObject;
import data_access.FilePhotoStorage;
import data_access.FileUserDataAccessObject;
import data_access.PasswordHasher;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;

import interface_adapter.register.RegisterController;
import interface_adapter.register.RegisterPresenter;
import interface_adapter.register.RegisterState;
import interface_adapter.register.RegisterViewModel;

import interface_adapter.write_journal_entry.WriteJournalEntryController;
import interface_adapter.write_journal_entry.WriteJournalEntryPresenter;
import interface_adapter.write_journal_entry.WriteJournalEntryViewModel;

import use_case.login.LoginInteractor;
import use_case.register.RegisterInteractor;
import use_case.write_journal_entry.WriteJournalEntryInteractor;

import view.LoginView;
import view.RegisterView;
import view.DashboardView;
import view.WriteJournalEntryView;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {

    private static final Path DATA_DIRECTORY = Paths.get("data");

    private static final String DEMO_TRIP_ID = "demo-trip";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createAndShow);
    }

    private static void createAndShow() {

        // Shared account storage and password hashing.
        FileUserDataAccessObject userDataAccess =
                new FileUserDataAccessObject(
                        DATA_DIRECTORY.resolve("users.json"));

        PasswordHasher passwordHasher = new PasswordHasher();
        SessionManager sessionManager = new SessionManager();

        // Application navigation.
        CardLayout cardLayout = new CardLayout();
        JPanel cards = new JPanel(cardLayout);

        // Login use case.
        LoginViewModel loginViewModel = new LoginViewModel();

        LoginPresenter loginPresenter =
                new LoginPresenter(loginViewModel);

        LoginInteractor loginInteractor =
                new LoginInteractor(
                        userDataAccess,
                        loginPresenter,
                        passwordHasher);

        LoginController loginController =
                new LoginController(loginInteractor);

        // Registration use case.
        RegisterViewModel registerViewModel =
                new RegisterViewModel();

        RegisterPresenter registerPresenter =
                new RegisterPresenter(registerViewModel);

        RegisterInteractor registerInteractor =
                new RegisterInteractor(
                        userDataAccess,
                        registerPresenter,
                        passwordHasher);

        RegisterController registerController =
                new RegisterController(registerInteractor);

        // Login and registration screens.
        LoginView loginView = new LoginView(
                loginController,
                loginViewModel,
                () -> cardLayout.show(cards, "register"));

        RegisterView registerView = new RegisterView(
                registerController,
                registerViewModel,
                () -> cardLayout.show(cards, "login"));


        // Currency Conversion use case.
        CurrencyConversionViewModel currencyViewModel =
                new CurrencyConversionViewModel();

        CurrencyConversionOutputBoundary currencyPresenter =
                new CurrencyConversionPresenter(currencyViewModel);

        CurrencyConversionGateway currencyGateway =
                new FrankfurterCurrencyGateway();

        CurrencyConversionInputBoundary currencyInteractor =
                new CurrencyConversionInteractor(
                        currencyGateway, currencyPresenter);

        CurrencyConversionController currencyController =
                new CurrencyConversionController(currencyInteractor);

        CurrencyConversionView currencyView =
                new CurrencyConversionView(
                        currencyController, currencyViewModel);


        // Weather Forecast use case.
        WeatherForecastViewModel weatherViewModel =
                new WeatherForecastViewModel();

        WeatherForecastOutputBoundary weatherPresenter =
                new WeatherForecastPresenter(weatherViewModel);

        WeatherForecastGateway weatherGateway =
                new OpenMeteoWeatherGateway();

        WeatherForecastInputBoundary weatherInteractor =
                new WeatherForecastInteractor(
                        weatherGateway, weatherPresenter);

        WeatherForecastController weatherController =
                new WeatherForecastController(weatherInteractor);

        WeatherForecastView weatherView =
                new WeatherForecastView(
                        weatherController, weatherViewModel);

        // Personalized dashboard.

        DashboardView dashboardView = new DashboardView(
                // Open Journal
                () -> {if (sessionManager.isLoggedIn()) {
                        cardLayout.show(cards, "journal");
                    }
                },

                // Open Currency Conversion
                () -> {if (sessionManager.isLoggedIn()) {
                        cardLayout.show(cards, "currency");
                    }
                },

                // Open Weather Forecast
                () -> {if (sessionManager.isLoggedIn()) {
                        cardLayout.show(cards, "weather");
                    }
                },


                // Logout
                () -> {sessionManager.logout();

                    loginViewModel.setState(new LoginState());
                    registerViewModel.setState(new RegisterState());

                    loginView.clearFields();
                    registerView.clearFields();

                    dashboardViewReset(cards);
                    cardLayout.show(cards, "login");
                }
        );


        // Navigate to dashboard after successful login.
        loginViewModel.addPropertyChangeListener(event -> {
            LoginState state = loginViewModel.getState();

            if (state.isLoggedIn()) {
                sessionManager.login(
                        state.getUserId(),
                        state.getUsername());

                dashboardView.setUsername(
                        sessionManager.getUsername());

                cardLayout.show(cards, "dashboard");
            }
        });

        // Existing journal use case.
        FileJournalDataAccessObject journalDataAccess =
                new FileJournalDataAccessObject(
                        DATA_DIRECTORY.resolve("journal.json"));

        FilePhotoStorage photoStorage =
                new FilePhotoStorage(
                        DATA_DIRECTORY.resolve("photos"));

        WriteJournalEntryViewModel journalViewModel =
                new WriteJournalEntryViewModel();

        journalViewModel.getState().setTripId(DEMO_TRIP_ID);

        WriteJournalEntryPresenter journalPresenter =
                new WriteJournalEntryPresenter(journalViewModel);

        WriteJournalEntryInteractor journalInteractor =
                new WriteJournalEntryInteractor(
                        journalDataAccess,
                        photoStorage,
                        journalPresenter);

        WriteJournalEntryController journalController =
                new WriteJournalEntryController(journalInteractor);

        WriteJournalEntryView journalView =
                new WriteJournalEntryView(
                        journalViewModel,
                        journalController);

        // Journal screen with dashboard navigation.
        JPanel journalPanel = new JPanel(new BorderLayout());

        JButton backButton = new JButton("Back to Dashboard");

        backButton.addActionListener(e -> {
            if (sessionManager.isLoggedIn()) {
                cardLayout.show(cards, "dashboard");
            } else {
                cardLayout.show(cards, "login");
            }
        });

        journalPanel.add(backButton, BorderLayout.NORTH);
        journalPanel.add(journalView, BorderLayout.CENTER);


        // Currency Conversion screen with dashboard navigation.
        JPanel currencyPanel = new JPanel(new BorderLayout());

        JButton currencyBackButton =
                new JButton("Back to Dashboard");

        currencyBackButton.addActionListener(e -> {
            if (sessionManager.isLoggedIn()) {
                cardLayout.show(cards, "dashboard");
            } else {
                cardLayout.show(cards, "login");
            }
        });

        currencyPanel.add(currencyBackButton, BorderLayout.NORTH);
        currencyPanel.add(currencyView, BorderLayout.CENTER);


        // Weather screen with dashboard navigation.
        JPanel weatherPanel = new JPanel(new BorderLayout());

        JButton weatherBackButton =
                new JButton("Back to Dashboard");

        weatherBackButton.addActionListener(e -> {
            if (sessionManager.isLoggedIn()) {
                cardLayout.show(cards, "dashboard");
            } else {
                cardLayout.show(cards, "login");
            }
        });

        weatherPanel.add(weatherBackButton, BorderLayout.NORTH);
        weatherPanel.add(weatherView, BorderLayout.CENTER);


        // Register all application screens.
        cards.add(loginView, "login");
        cards.add(registerView, "register");
        cards.add(dashboardView, "dashboard");
        cards.add(journalPanel, "journal");
        cards.add(currencyPanel, "currency");
        cards.add(weatherPanel, "weather");

        // Create the application window.
        JFrame frame = new JFrame("Roamly - Travel Planner & Journal");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(cards);
        frame.setMinimumSize(new Dimension(700, 550));
        frame.pack();
        frame.setLocationRelativeTo(null);

        cardLayout.show(cards, "login");

        frame.setVisible(true);
    }

    private static void dashboardViewReset(JPanel cards) {
        for (Component component : cards.getComponents()) {
            if (component instanceof DashboardView) {
                ((DashboardView) component).setUsername("");
            }
        }
    }
}
