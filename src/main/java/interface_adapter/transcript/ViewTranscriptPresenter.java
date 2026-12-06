package interface_adapter.transcript;

import interface_adapter.ViewManagerModel;
import entity.EventRecord;
import use_case.view_transcript.TranscriptOutputData;
import use_case.view_transcript.PastRunOutputData;
import use_case.view_transcript.ViewTranscriptOutputBoundary;

import java.util.List;

public final class ViewTranscriptPresenter implements ViewTranscriptOutputBoundary {
    private final TranscriptViewModel transcript;
    private final PastRunsViewModel pastRuns;
    private final ViewManagerModel views;

    public ViewTranscriptPresenter(TranscriptViewModel transcript, PastRunsViewModel pastRuns,
                                   ViewManagerModel views) {
        this.transcript = transcript;
        this.pastRuns = pastRuns;
        this.views = views;
    }

    @Override
    public void prepareTranscriptView(TranscriptOutputData output) {
        transcript.setState(new TranscriptState(
                "Transcript — " + output.summary().status(),
                "Academic Survival: " + output.summary().academicSurvival()
                        + "   Grade: " + output.summary().gradeLetter(),
                makeRows(output), makeDayDetails(output), ""));
        transcript.firePropertyChanged();
        views.setState(transcript.getViewName());
        views.firePropertyChanged();
    }

    @Override
    public void preparePastRunsView(List<PastRunOutputData> runs) {
        List<PastRunRow> rows = runs.stream().map(run -> new PastRunRow(run.runId(), run.status(),
                Integer.toString(run.daysSurvived()), Integer.toString(run.academicSurvival()),
                run.gradeLetter())).toList();
        pastRuns.setState(new PastRunsState(rows, ""));
        pastRuns.firePropertyChanged();
    }

    @Override
    public void preparePastRunsFailView(String message) {
        pastRuns.setState(new PastRunsState(pastRuns.getState().runs(), message));
        pastRuns.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String message) {
        TranscriptState state = transcript.getState();
        transcript.setState(new TranscriptState(state.title(), state.grade(), state.rows(),
                state.dayDetails(), message));
        transcript.firePropertyChanged(TranscriptViewModel.ERROR_PROPERTY);
    }

    private List<TranscriptRow> makeRows(TranscriptOutputData output) {
        return output.daySummaries().stream().map(day -> new TranscriptRow(
                Integer.toString(day.day()), day.weather(), Integer.toString(day.energy()),
                Integer.toString(day.sanity()), Integer.toString(day.academicSurvival()),
                Integer.toString(day.money()), eventsForDay(output.events(), day.day()))).toList();
    }

    private List<DayTranscriptRow> makeDayDetails(TranscriptOutputData output) {
        return output.daySummaries().stream().map(day -> new DayTranscriptRow(
                Integer.toString(day.day()), day.weather(), Integer.toString(day.energy()),
                Integer.toString(day.sanity()), Integer.toString(day.academicSurvival()),
                Integer.toString(day.money()), output.events().stream()
                        .filter(event -> event.day() == day.day())
                        .map(EventRecord::message)
                        .filter(message -> !message.isBlank())
                        .toList())).toList();
    }

    private String eventsForDay(List<EventRecord> events, int day) {
        return events.stream().filter(event -> event.day() == day)
                .map(EventRecord::message).filter(message -> !message.isBlank())
                .collect(java.util.stream.Collectors.joining(" | "));
    }
}
