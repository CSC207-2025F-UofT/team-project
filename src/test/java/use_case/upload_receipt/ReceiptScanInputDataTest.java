
package use_case.upload_receipt;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ReceiptScanInputDataTest {

    // Tests that an empty image is rejected.
    @Test
    void emptyImageTest() {
        assertThrows(IllegalArgumentException.class, () ->
                new ReceiptScanInputData(
                        new byte[0],
                        "image/jpeg"
                )
        );
    }

    // Tests that a null image is rejected.
    @Test
    void nullImageTest() {
        assertThrows(IllegalArgumentException.class, () ->
                new ReceiptScanInputData(
                        null,
                        "image/jpeg"
                )
        );
    }

    // Tests that a null MIME type is rejected.
    @Test
    void nullMimeTypeTest() {
        assertThrows(IllegalArgumentException.class, () ->
                new ReceiptScanInputData(
                        new byte[]{1, 2, 3},
                        null
                )
        );
    }

    // Tests that a blank MIME type is rejected.
    @Test
    void blankMimeTypeTest() {
        assertThrows(IllegalArgumentException.class, () ->
                new ReceiptScanInputData(
                        new byte[]{1, 2, 3},
                        " "
                )
        );
    }

    // Tests that the original image data cannot be modified externally.
    @Test
    void imageDataIntegrityTest() {
        byte[] originalImage = {1, 2, 3};

        ReceiptScanInputData inputData =
                new ReceiptScanInputData(originalImage, "image/jpeg");

        // Changing the original array should not affect the stored image.
        originalImage[0] = 99;

        assertEquals(1, inputData.getImageBytes()[0]);

        // Changing the returned array should not affect the stored image.
        byte[] returnedImage = inputData.getImageBytes();
        returnedImage[1] = 99;

        assertEquals(2, inputData.getImageBytes()[1]);
    }
}
