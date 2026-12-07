
package use_case.upload_receipt;


 // Output boundary for the receipt scanning use case.

public interface ReceiptScanOutputBoundary {

    void prepareSuccessView(ReceiptScanOutputData outputData);

    void prepareFailView(String errorMessage);
}
