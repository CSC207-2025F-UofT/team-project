
package interface_adapter.upload_receipt;

import use_case.upload_receipt.ReceiptScanOutputBoundary;
import use_case.upload_receipt.ReceiptScanOutputData;


 // Presents receipt scanning results to the view model.

public class ReceiptScanPresenter implements ReceiptScanOutputBoundary {

    private final ReceiptScanViewModel viewModel;

    public ReceiptScanPresenter(ReceiptScanViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ReceiptScanOutputData outputData) {
        viewModel.setReceiptData(
                outputData.getMerchant(),
                outputData.getTotal(),
                outputData.getDate(),
                outputData.getCurrency()
        );
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setError(true);
        viewModel.setMessage(errorMessage);
    }
}
