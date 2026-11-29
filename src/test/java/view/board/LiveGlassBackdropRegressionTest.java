package view.board;

import org.junit.jupiter.api.Test;

class LiveGlassBackdropRegressionTest {
    @Test void glassShowsCurrentDragFrameWithoutDiscardingIdleCache() throws Exception {
        LiveGlassBackdropSmoke.verify();
    }
}
