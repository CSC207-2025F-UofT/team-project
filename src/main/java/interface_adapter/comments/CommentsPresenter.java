package interface_adapter.comments;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import use_case.comments.CommentOutputBoundary;
import use_case.comments.CommentOutputData;
import use_case.comments.CurrentUserProvider;

/**
 * Converts authorized use-case results into the text and state needed by the comments screen.
 */
public final class CommentsPresenter implements CommentOutputBoundary {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, HH:mm").withZone(ZoneId.systemDefault());
    private static final int EXCERPT_LENGTH = 180;
    private final CommentsViewModel model;
    private final CurrentUserProvider session;

    public CommentsPresenter(CommentsViewModel model, CurrentUserProvider session) {
        this.model = model;
        this.session = session;
    }

    @Override
    public void prepareSuccessView(CommentOutputData output) {
        if (output.getViewer().equals(session.getCurrentUsername())) {
            List<CommentsState.Entry> entries =
                    output.getEntries().stream().map(this::toDisplayEntry).collect(Collectors.toList());
            model.show(
                    new CommentsState(
                            output.getViewer(),
                            output.getPaperId(),
                            output.getVisibility(),
                            entries,
                            output.getSelectedId(),
                            output.getMessage()));
        } else {
            model.clear();
        }
    }

    @Override
    public void prepareFailView(String message) {
        if (session.getCurrentUsername() == null) {
            model.clear();
        }
        model.fail(message);
    }

    private CommentsState.Entry toDisplayEntry(CommentOutputData.Entry entry) {
        String author = entry.getAuthor() + (entry.isEditable() ? " (you)" : "");
        String edited = entry.getUpdatedAt().equals(entry.getCreatedAt()) ? "" : " · edited";
        String compactText = entry.getText().replaceAll("\\s+", " ");
        String excerpt =
                compactText.length() > EXCERPT_LENGTH
                        ? compactText.substring(0, EXCERPT_LENGTH) + "…"
                        : compactText;
        String rowText =
                author + " · " + DATE_FORMAT.format(entry.getUpdatedAt()) + edited + "\n" + excerpt;
        return new CommentsState.Entry(
                entry.getId(), entry.getAuthor(), entry.getText(), entry.isEditable(), rowText);
    }
}
