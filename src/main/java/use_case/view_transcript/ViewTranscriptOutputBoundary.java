package use_case.view_transcript;

import java.util.List;

public interface ViewTranscriptOutputBoundary {
    void prepareTranscriptView(TranscriptOutputData output);
    void preparePastRunsView(List<PastRunOutputData> runs);
    void preparePastRunsFailView(String message);
    void prepareFailView(String message);
}
