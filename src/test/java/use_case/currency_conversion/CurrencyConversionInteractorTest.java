package use_case.currency_conversion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CurrencyConversionInteractorTest {

    @Test
    void testSuccessfulConversion() {

        // Fake Gateway: 1 CAD = 110 JPY
        CurrencyConversionGateway gateway =
                (fromCurrency, toCurrency) -> 110.0;

        // Fake Presenter
        TestPresenter presenter = new TestPresenter();

        CurrencyConversionInteractor interactor =
                new CurrencyConversionInteractor(gateway, presenter);

        CurrencyConversionInputData inputData =
                new CurrencyConversionInputData(
                        100.0, "CAD", "JPY");

        interactor.execute(inputData);

        assertNotNull(presenter.outputData);
        assertEquals(11000.0,
                presenter.outputData.getConvertedAmount(), 0.001);
        assertEquals(110.0,
                presenter.outputData.getExchangeRate(), 0.001);
        assertEquals("JPY",
                presenter.outputData.getTargetCurrency());
        assertNull(presenter.error);
    }
    @Test
    void testUsdConversion() {

        CurrencyConversionGateway gateway =
                (fromCurrency, toCurrency) -> {
                    assertEquals("CAD", fromCurrency);
                    assertEquals("USD", toCurrency);
                    return 0.7;
                };

        TestPresenter presenter = new TestPresenter();

        CurrencyConversionInteractor interactor =
                new CurrencyConversionInteractor(gateway, presenter);

        CurrencyConversionInputData inputData =
                new CurrencyConversionInputData(
                        200.0, "CAD", "USD"
                );

        interactor.execute(inputData);

        assertNotNull(presenter.outputData);
        assertEquals(
                140.0,
                presenter.outputData.getConvertedAmount(),
                0.001
        );
        assertEquals(
                "USD",
                presenter.outputData.getTargetCurrency()
        );
        assertNull(presenter.error);
    }

    @Test
    void testNegativeAmount() {

        CurrencyConversionGateway gateway =
                (fromCurrency, toCurrency) -> 110.0;

        TestPresenter presenter = new TestPresenter();

        CurrencyConversionInteractor interactor =
                new CurrencyConversionInteractor(gateway, presenter);

        CurrencyConversionInputData inputData =
                new CurrencyConversionInputData(
                        -100.0, "CAD", "JPY");

        interactor.execute(inputData);

        assertEquals("Invalid amount.", presenter.error);
        assertNull(presenter.outputData);
    }

    @Test
    void testApiFailure() {

        CurrencyConversionGateway gateway =
                (fromCurrency, toCurrency) -> {
                    throw new RuntimeException("API unavailable");
                };

        TestPresenter presenter = new TestPresenter();

        CurrencyConversionInteractor interactor =
                new CurrencyConversionInteractor(gateway, presenter);

        CurrencyConversionInputData inputData =
                new CurrencyConversionInputData(
                        100.0, "CAD", "JPY");

        interactor.execute(inputData);

        assertEquals(
                "Unable to retrieve the exchange rate.",
                presenter.error);
        assertNull(presenter.outputData);
    }

    // Fake Presenter used to capture the Interactor's output
    private static class TestPresenter
            implements CurrencyConversionOutputBoundary {

        private CurrencyConversionOutputData outputData;
        private String error;

        @Override
        public void prepareSuccessView(
                CurrencyConversionOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }
}

