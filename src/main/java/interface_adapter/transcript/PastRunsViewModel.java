package interface_adapter.transcript;

import interface_adapter.ViewModel;

public final class PastRunsViewModel extends ViewModel<PastRunsState> {
    public PastRunsViewModel() {
        super("past runs");
        setState(PastRunsState.empty());
    }
}
