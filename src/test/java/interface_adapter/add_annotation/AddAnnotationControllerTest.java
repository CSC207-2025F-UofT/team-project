package interface_adapter.add_annotation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import use_case.add_annotation.AddAnnotationInputBoundary;
import use_case.add_annotation.AddAnnotationInputData;

public class AddAnnotationControllerTest {
    @Test 
    void addAnnotation_forwardsPositionWithAllNullCoordinatesToInputBoundary() {
        final AddAnnotationInputData[] received = new AddAnnotationInputData[1];
        final AddAnnotationInputBoundary boundary = inputData -> received[0] = inputData;
        final AddAnnotationController controller = new AddAnnotationController(boundary);

        controller.addAnnotation(
            "doc-1",
            1,
            new AddAnnotationControllerPosition(null, null, null, null),
            "x",
            "manual",
            null);

        assertNotNull(received[0], "the request should reach the input boundary");
        assertEquals("doc-1", received[0].getDocumentId());
        assertEquals(1, received[0].getPage());
        assertNull(received[0].getX());
        assertNull(received[0].getY());
        assertNull(received[0].getWidth());
        assertNull(received[0].getHeight());
    }
    void addAnnotation_forwardsPositionWithRealCoordinatesToInputBoundary() {
        final AddAnnotationInputData[] received = new AddAnnotationInputData[1];
        final AddAnnotationInputBoundary boundary = inputData -> received[0] = inputData;
        final AddAnnotationController controller = new AddAnnotationController(boundary);

        controller.addAnnotation(
            "doc-1",
            1,
            new AddAnnotationControllerPosition(1.0, 2.0, 3.0, 4.0),
            "x",
            "manual",
            null);

        assertNotNull(received[0], "the request should reach the input boundary");
        assertEquals("doc-1", received[0].getDocumentId());
        assertEquals(1, received[0].getPage());
        assertEquals(1.0, received[0].getX());
        assertEquals(2.0, received[0].getY());
        assertEquals(3.0, received[0].getWidth());
        assertEquals(4.0, received[0].getHeight());
    }
}
