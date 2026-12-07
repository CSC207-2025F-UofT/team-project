package use_case.upload_receipt;


 // Input boundary for the receipt scanning use case.

public interface ReceiptScanInputBoundary {

    void execute(ReceiptScanInputData inputData);
}

