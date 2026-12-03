package interface_adapter.export_journal;

import interface_adapter.ViewModel;

/**
 * View model for the export view.
 */
public class ExportJournalViewModel extends ViewModel<ExportJournalState> {
    public static final String VIEW_NAME = "export journal";

    public ExportJournalViewModel() {
        super(VIEW_NAME);
        setState(new ExportJournalState());
    }
}
