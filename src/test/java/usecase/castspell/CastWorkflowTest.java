package usecase.castspell;

import org.junit.jupiter.api.Test;

class CastWorkflowTest {
    @Test void realGameCastRecordsActionAndDefersDamage() {
        CastInteractorCheck.main(new String[0]);
    }

    @Test void pendingCastStorageRetainsTheEntity() {
        PendingCastStorageCheck.main(new String[0]);
    }
}
