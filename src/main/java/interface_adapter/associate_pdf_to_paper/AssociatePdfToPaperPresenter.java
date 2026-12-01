package interface_adapter.associate_pdf_to_paper;

import use_case.associate_pdf_to_paper.AssociatePdfToPaperOutputBoundary;

public class AssociatePdfToPaperPresenter implements AssociatePdfToPaperOutputBoundary {
    private final AssociatePdfToPaperViewModel viewModel;

    public AssociatePdfToPaperPresenter(AssociatePdfToPaperViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView() {
        viewModel.getState().setMessage("PDF attached to the paper.");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}