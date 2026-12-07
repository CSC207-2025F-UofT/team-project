package interface_adapter.upload_pdf;

import use_case.upload_pdf.UploadPdfOutputBoundary;

public class UploadPdfPresenter implements UploadPdfOutputBoundary {
    private final UploadPdfViewModel viewModel;

    public UploadPdfPresenter(UploadPdfViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView() {
        viewModel.getState().setMessage("PDF uploaded.");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}