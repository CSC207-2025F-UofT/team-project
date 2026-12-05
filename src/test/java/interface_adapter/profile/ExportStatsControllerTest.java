package interface_adapter.profile;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import use_case.export_stats.ExportStatsInputData;

/** Tests for ExportStatsController: it passes the username and the chosen file path unchanged. */
class ExportStatsControllerTest {

    private ExportStatsInputData received;

    @Test
    void executePassesUsernameAndFilePath() {
        new ExportStatsController(inputData -> received = inputData)
                .execute("arnab", "/tmp/my-stats");

        assertEquals("arnab", received.getUsername());
        assertEquals("/tmp/my-stats", received.getFilePath());
    }
}
