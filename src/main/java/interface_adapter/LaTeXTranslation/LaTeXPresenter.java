package interface_adapter.LaTeXTranslation;

import use_case.LaTeXTranslation.LaTeXOutputBoundary;
import use_case.LaTeXTranslation.LaTeXOutputData;

public class LaTeXPresenter implements LaTeXOutputBoundary {
    private final LaTeXViewModel viewModel;

    public LaTeXPresenter(LaTeXViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(LaTeXOutputData c) {
        LaTeXState state = viewModel.getState();
        state.setLatexCode(c.getLatexCode());
        state.setErrorMessage(null);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        LaTeXState state = viewModel.getState();
        state.setLatexCode(null);
        state.setErrorMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}
