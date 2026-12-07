package use_case.view_transcript;

import java.time.Instant;
import java.util.UUID;

public record PastRunOutputData(UUID runId, String status, int daysSurvived,
                                int academicSurvival, String gradeLetter, Instant finishedAt) { }
