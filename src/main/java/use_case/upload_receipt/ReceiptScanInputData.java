
package use_case.upload_receipt;


 // Holds the image data required to scan a receipt.

public final class ReceiptScanInputData {

    private final byte[] imageBytes;
    private final String mimeType;

    public ReceiptScanInputData(byte[] imageBytes, String mimeType) {
        if (imageBytes == null || imageBytes.length == 0) {
            throw new IllegalArgumentException("Receipt image cannot be empty.");
        }

        if (mimeType == null || mimeType.isBlank()) {
            throw new IllegalArgumentException("Image MIME type is required.");
        }

        this.imageBytes = imageBytes.clone();
        this.mimeType = mimeType;
    }

    public byte[] getImageBytes() {
        return imageBytes.clone();
    }

    public String getMimeType() {
        return mimeType;
    }
}
