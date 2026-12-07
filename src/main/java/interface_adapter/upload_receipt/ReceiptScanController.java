
package interface_adapter.upload_receipt;

import use_case.upload_receipt.ReceiptScanInputBoundary;
import use_case.upload_receipt.ReceiptScanInputData;


 // Controller for the receipt scanning feature.
public class ReceiptScanController {

    private final ReceiptScanInputBoundary receiptScanInteractor;

    public ReceiptScanController(ReceiptScanInputBoundary receiptScanInteractor) {
        this.receiptScanInteractor = receiptScanInteractor;
    }

    public void execute(byte[] imageBytes, String mimeType) {
        ReceiptScanInputData inputData =
                new ReceiptScanInputData(imageBytes, mimeType);

        receiptScanInteractor.execute(inputData);
    }
}
