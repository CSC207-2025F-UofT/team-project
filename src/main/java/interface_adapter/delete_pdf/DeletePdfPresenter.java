package interface_adapter.delete_pdf;

import use_case.delete_pdf.DeletePdfOutputBoundary;

public class DeletePdfPresenter implements DeletePdfOutputBoundary {
    private final DeletePdfViewModel viewModel;

    public DeletePdfPresenter(DeletePdfViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView() {
        viewModel.getState().setMessage("PDF deleted.");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}