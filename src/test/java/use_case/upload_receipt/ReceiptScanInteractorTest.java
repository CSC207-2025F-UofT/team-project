
package use_case.upload_receipt;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class ReceiptScanInteractorTest {

    // Fake presenter
    private static class OutputRecorder
            implements ReceiptScanOutputBoundary {

        ReceiptScanOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(ReceiptScanOutputData data) {
            success = data;
        }

        @Override
        public void prepareFailView(String error) {
            failure = error;
        }
    }

    // Tests that receipt information is successfully extracted and returned.
    @Test
    void successTest() {
        ReceiptScanOutputData receiptData =
                new ReceiptScanOutputData(
                        "Walmart",
                        new BigDecimal("45.99"),
                        LocalDate.of(2026, 12, 1),
                        "CAD"
                );

        ReceiptScannerDataAccessInterface scanner =
                (imageBytes, mimeType) -> receiptData;

        OutputRecorder recorder = new OutputRecorder();

        ReceiptScanInteractor interactor =
                new ReceiptScanInteractor(scanner, recorder);

        ReceiptScanInputData inputData =
                new ReceiptScanInputData(
                        new byte[]{1, 2, 3},
                        "image/jpeg"
                );

        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertEquals("Walmart", recorder.success.getMerchant());
        assertEquals(new BigDecimal("45.99"),
                recorder.success.getTotal());
        assertEquals(LocalDate.of(2026, 12, 1),
                recorder.success.getDate());
        assertEquals("CAD", recorder.success.getCurrency());
        assertNull(recorder.failure);
    }

    // Tests that an IOException during scanning is handled correctly.
    @Test
    void failureIOExceptionTest() {
        ReceiptScannerDataAccessInterface scanner =
                (imageBytes, mimeType) -> {
                    throw new IOException("Connection failed");
                };

        OutputRecorder recorder = new OutputRecorder();

        ReceiptScanInteractor interactor =
                new ReceiptScanInteractor(scanner, recorder);

        ReceiptScanInputData inputData =
                new ReceiptScanInputData(
                        new byte[]{1, 2, 3},
                        "image/jpeg"
                );

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertEquals(
                "Unable to scan receipt: Connection failed",
                recorder.failure
        );
    }

    // Tests that unexpected runtime errors during scanning are handled.
    @Test
    void failureRuntimeExceptionTest() {
        ReceiptScannerDataAccessInterface scanner =
                (imageBytes, mimeType) -> {
                    throw new IllegalStateException("Unexpected error");
                };

        OutputRecorder recorder = new OutputRecorder();

        ReceiptScanInteractor interactor =
                new ReceiptScanInteractor(scanner, recorder);

        ReceiptScanInputData inputData =
                new ReceiptScanInputData(
                        new byte[]{1, 2, 3},
                        "image/jpeg"
                );

        interactor.execute(inputData);

        assertNull(recorder.success);
        assertEquals(
                "Unable to scan receipt: Unexpected error",
                recorder.failure
        );
    }
}
