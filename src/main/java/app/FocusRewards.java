package app;

import entity.FocusSession;
import interface_adapter.companion.CompanionController;
import java.util.ArrayList;
import java.util.List;
import use_case.focus.FocusTimerInputBoundary;

/** Reconciles durable focus entries with Luna's existing processed-ID set. */
final class FocusRewards {
    private FocusRewards() {
    }

    static void recover(FocusTimerInputBoundary focus, CompanionController companion, boolean reportEmpty) {
        List<String> ids = new ArrayList<>();
        for (FocusSession session : focus.getSessions()) {
            if (session.isRewardEligible()) {
                ids.add(session.getId());
            }
        }
        companion.recoverRewards(ids, reportEmpty);
    }
}
