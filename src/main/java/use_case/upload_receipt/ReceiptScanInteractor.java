
package use_case.upload_receipt;

import java.io.IOException;

/**
 * Coordinates the receipt scanning workflow.
 */
public class ReceiptScanInteractor implements ReceiptScanInputBoundary {

    private final ReceiptScannerDataAccessInterface receiptScanner;
    private final ReceiptScanOutputBoundary outputBoundary;

    public ReceiptScanInteractor(
            ReceiptScannerDataAccessInterface receiptScanner,
            ReceiptScanOutputBoundary outputBoundary) {

        this.receiptScanner = receiptScanner;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(ReceiptScanInputData inputData) {

        try {
            ReceiptScanOutputData outputData = receiptScanner.scanReceipt(
                    inputData.getImageBytes(),
                    inputData.getMimeType()
            );

            outputBoundary.prepareSuccessView(outputData);

        } catch (IOException | RuntimeException exception) {
            outputBoundary.prepareFailView(
                    "Unable to scan receipt: " + exception.getMessage()
            );
        }
    }
}
