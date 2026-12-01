package app;

import org.junit.jupiter.api.Test;

class PhasePdfWheelRegressionTest {
    @Test void preciseWheelChangesAxesWithoutRegeneratingStaticPngForEveryEvent() throws Exception {
        PhasePdfWheelSmoke.verify();
    }
}
