package use_case.generate_palette;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GeneratePaletteInteractorTest {

    private static final List<String> SAMPLE_COLOURS = List.of(
            "#1A0000", "#4D0000", "#800000", "#B30000", "#E60000", "#FF1A1A");

    private static class OutputRecorder implements GeneratePaletteOutputBoundary {
        GeneratePaletteOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(GeneratePaletteOutputData data) {
            success = data;
        }

        @Override
        public void prepareFailView(String error) {
            failure = error;
        }
    }

    private static class FakeColourApiDataAccessObject implements GeneratePaletteDataAccessInterface {
        List<String> colours;
        boolean throwError;
        int calls;
        String lastBase;
        String lastScheme;
        int lastCount;

        FakeColourApiDataAccessObject(List<String> colours) {
            this.colours = colours;
        }

        @Override
        public List<String> getScheme(String baseColour, String schemeType, int count) {
            calls++;
            lastBase = baseColour;
            lastScheme = schemeType;
            lastCount = count;
            if (throwError) {
                throw new RuntimeException("Network is down");
            }
            return colours;
        }
    }

    @Test
    void successTest() {
        GeneratePaletteInputData inputData = new GeneratePaletteInputData("#FF0000", "monochrome");
        FakeColourApiDataAccessObject colourApi = new FakeColourApiDataAccessObject(SAMPLE_COLOURS);
        OutputRecorder recorder = new OutputRecorder();

        GeneratePaletteInputBoundary interactor = new GeneratePaletteInteractor(colourApi, recorder);
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertEquals("#FF0000", recorder.success.getBaseColour());
        assertEquals("monochrome", recorder.success.getSchemeType());
        assertEquals(SAMPLE_COLOURS, recorder.success.getColours());
        assertNull(recorder.failure);
        assertEquals(1, colourApi.calls);
        assertEquals("monochrome", colourApi.lastScheme);
        assertEquals(6, colourApi.lastCount);
    }

    @Test
    void successTrimsAndUppercasesBaseColourTest() {
        GeneratePaletteInputData inputData = new GeneratePaletteInputData("  #abcdef  ", "analogic");
        FakeColourApiDataAccessObject colourApi = new FakeColourApiDataAccessObject(SAMPLE_COLOURS);
        OutputRecorder recorder = new OutputRecorder();

        GeneratePaletteInputBoundary interactor = new GeneratePaletteInteractor(colourApi, recorder);
        interactor.execute(inputData);

        assertNotNull(recorder.success);
        assertEquals("#ABCDEF", recorder.success.getBaseColour());
        assertNull(recorder.failure);
        assertEquals("#ABCDEF", colourApi.lastBase);
    }

    @Test
    void successAllSchemeTypesTest() {
        FakeColourApiDataAccessObject colourApi = new FakeColourApiDataAccessObject(SAMPLE_COLOURS);

        for (String scheme : GeneratePaletteInteractor.SCHEME_TYPES) {
            GeneratePaletteInputData inputData = new GeneratePaletteInputData("#123456", scheme);
            OutputRecorder recorder = new OutputRecorder();

            GeneratePaletteInputBoundary interactor = new GeneratePaletteInteractor(colourApi, recorder);
            interactor.execute(inputData);

            assertNotNull(recorder.success);
            assertEquals(scheme, recorder.success.getSchemeType());
            assertNull(recorder.failure);
        }
    }

    @Test
    void failureInvalidBaseColourTest() {
        GeneratePaletteInputData inputData = new GeneratePaletteInputData("FF0000", "monochrome");
        FakeColourApiDataAccessObject colourApi = new FakeColourApiDataAccessObject(SAMPLE_COLOURS);
        OutputRecorder recorder = new OutputRecorder();

        GeneratePaletteInputBoundary interactor = new GeneratePaletteInteractor(colourApi, recorder);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Base colour must be a hex code like #FFFFFF.", recorder.failure);
        assertEquals(0, colourApi.calls);
    }

    @Test
    void failureUnknownSchemeTest() {
        GeneratePaletteInputData inputData = new GeneratePaletteInputData("#FF0000", "rainbow");
        FakeColourApiDataAccessObject colourApi = new FakeColourApiDataAccessObject(SAMPLE_COLOURS);
        OutputRecorder recorder = new OutputRecorder();

        GeneratePaletteInputBoundary interactor = new GeneratePaletteInteractor(colourApi, recorder);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Please choose a scheme type.", recorder.failure);
        assertEquals(0, colourApi.calls);
    }

    @Test
    void failureNoColoursReturnedTest() {
        GeneratePaletteInputData inputData = new GeneratePaletteInputData("#FF0000", "quad");
        FakeColourApiDataAccessObject colourApi = new FakeColourApiDataAccessObject(new ArrayList<>());
        OutputRecorder recorder = new OutputRecorder();

        GeneratePaletteInputBoundary interactor = new GeneratePaletteInteractor(colourApi, recorder);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("No colours were returned. Please try again.", recorder.failure);
    }

    @Test
    void failureApiUnreachableTest() {
        GeneratePaletteInputData inputData = new GeneratePaletteInputData("#FF0000", "complement");
        FakeColourApiDataAccessObject colourApi = new FakeColourApiDataAccessObject(SAMPLE_COLOURS);
        colourApi.throwError = true;
        OutputRecorder recorder = new OutputRecorder();

        GeneratePaletteInputBoundary interactor = new GeneratePaletteInteractor(colourApi, recorder);
        interactor.execute(inputData);

        assertNull(recorder.success);
        assertNotNull(recorder.failure);
        assertEquals("Couldn't reach The Color API. Check your internet connection and try again.",
                recorder.failure);
    }
}
