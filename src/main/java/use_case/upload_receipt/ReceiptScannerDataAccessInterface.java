package use_case.upload_receipt;

import java.io.IOException;

// Outward-facing contract for extracting information from a receipt image.

public interface ReceiptScannerDataAccessInterface {

    ReceiptScanOutputData scanReceipt(byte[] imageBytes, String mimeType) throws IOException;
}