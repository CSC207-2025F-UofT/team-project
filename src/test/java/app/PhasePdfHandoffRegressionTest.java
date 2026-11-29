package app;

import org.junit.jupiter.api.Test;

class PhasePdfHandoffRegressionTest {
    @Test void restoresLivePhaseInPdfAndPreservesExistingGraphBehavior() throws Exception {
        PhasePdfHandoffSmoke.verify();
    }
}
