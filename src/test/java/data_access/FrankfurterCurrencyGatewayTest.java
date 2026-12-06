package data_access;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FrankfurterCurrencyGatewayTest {

    @Test
    void testGetExchangeRate() {
        FrankfurterCurrencyGateway gateway =
                new FrankfurterCurrencyGateway();

        double rate = gateway.getExchangeRate("CAD", "JPY");

        System.out.println("CAD to JPY rate: " + rate);

        assertTrue(rate > 0);
        assertTrue(Double.isFinite(rate));
    }
}