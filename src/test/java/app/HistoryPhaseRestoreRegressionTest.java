package app;

import org.junit.jupiter.api.Test;

class HistoryPhaseRestoreRegressionTest {
    @Test void restoresIndependentInteractivePhaseCardsWithoutPublishingHistory() throws Exception {
        HistoryPhaseRestoreSmoke.verify();
    }
}
