package use_case.format_text;

import entity.TextStyle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.load_fonts.FontDataAccessInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for FormatTextInteractor using fake data access and presenter classes
 * Covers bold, italic, font changes and cursor only selections
 */
class FormatTextInteractorTest {
    private List<String> events;
    private FakeFontDataAccess fontDataAccess;
    private FakeFormatTextPresenter presenter;
    private FormatTextInteractor interactor;

    @BeforeEach
    void setUp(){
        events = new ArrayList<>();
        fontDataAccess = new FakeFontDataAccess(events);
        presenter = new FakeFormatTextPresenter(events);
        interactor = new FormatTextInteractor(presenter, fontDataAccess);
    }

    private TextStyle plain(){
        return new TextStyle(false, false, "Serif");
    }

    private void run(TextStyle current, FormatAction action, String newFont){
        interactor.execute(new FormatTextInputData(0, 5, current, action, newFont));
    }

    //Bold
    @Test
    void toggleBoldTurnBoldOn(){
        run(plain(), FormatAction.TOGGLE_BOLD, null);
        assertTrue(presenter.received.getNewStyle().isBold());
    }

    @Test
    void toggleBoldTurnsBoldOff(){
        run(new TextStyle(true, false, "Serif"), FormatAction.TOGGLE_BOLD, null);
        assertFalse(presenter.received.getNewStyle().isBold());
    }

    @Test
    void toggleBOldKeepsItalicAndFont(){
        run(new TextStyle(false, true, "Roboto"), FormatAction.TOGGLE_BOLD, null);
        TextStyle result = presenter.received.getNewStyle();
        assertTrue(result.isItalic());
        assertEquals("Roboto", result.getFontFamily());
    }

    //Italic
    @Test
    void toggleItalicTurnsItalicOn(){
        run(plain(), FormatAction.TOGGLE_ITALIC, null);
        assertTrue(presenter.received.getNewStyle().isItalic());
    }

    @Test
    void toggleItalicTurnsItalicOff(){
        run(new TextStyle(false, true, "Serif"), FormatAction.TOGGLE_ITALIC, null);
        assertFalse(presenter.received.getNewStyle().isItalic());
    }

    @Test
    void toggleItalicKeepsBoldAndFont(){
        run(new TextStyle(true, false, "Roboto"), FormatAction.TOGGLE_ITALIC, null);
        TextStyle result = presenter.received.getNewStyle();
        assertTrue(result.isBold());
        assertEquals("Roboto", result.getFontFamily());
    }

    //Font
    @Test
    void changeFontUsesTheNewFont(){
        run(plain(), FormatAction.CHANGE_FONT, "Lobster");
        assertEquals("Lobster", presenter.received.getNewStyle().getFontFamily());
    }

    @Test
    void changeFontKeepsBoldAndItalic(){
        run(new TextStyle(true, true, "Serif"), FormatAction.CHANGE_FONT, "Lobster");
        TextStyle result = presenter.received.getNewStyle();
        assertTrue(result.isBold());
        assertTrue(result.isItalic());
    }

    @Test
    void changeFontAsksDataAccessToMakeFontAvailable(){
        run(plain(), FormatAction.CHANGE_FONT, "Lobster");
        assertEquals(Collections.singletonList("Lobster"), fontDataAccess.requestedFonts);
    }

    @Test
    void changeFontMakesFontAvailableBeforeShowingTheResult(){
        run(plain(), FormatAction.CHANGE_FONT, "Lobster");
        assertEquals(List.of("makeAvailable:Lobster", "present"), events);
    }

    @Test
    void boldAndItalicDoNotTouchTheFontDataAccess(){
        run(plain(), FormatAction.TOGGLE_BOLD, null);
        run(plain(), FormatAction.TOGGLE_ITALIC, null);
        assertTrue(fontDataAccess.requestedFonts.isEmpty());
    }

    //Report style
    @Test
    void reportStyleLeavesTheStyleUnchanged(){
        run(new TextStyle(true, true, "Roboto"), FormatAction.REPORT_STYLE, null);
        TextStyle result = presenter.received.getNewStyle();
        assertTrue(result.isBold());
        assertTrue(result.isItalic());
        assertEquals("Roboto", result.getFontFamily());
    }

    @Test
    void reportStyleDoesNotTouchTheFontDataAccess(){
        run(plain(), FormatAction.REPORT_STYLE, null);
        assertTrue(fontDataAccess.requestedFonts.isEmpty());
    }

    @Test
    void executePassesTheSelectionRangeToThePresenter() {
        interactor.execute(new FormatTextInputData(3, 9, plain(), FormatAction.TOGGLE_BOLD, null));

        assertEquals(3, presenter.received.getStart());
        assertEquals(9, presenter.received.getEnd());
    }

    @Test
    void executePassesTheActionToThePresenter() {
        for (FormatAction action : FormatAction.values()) {
            run(plain(), action, "Lobster");

            assertEquals(action, presenter.received.getAction());
        }
    }

    @Test
    void executeCallsThePresenterExactlyOnce(){
        run(plain(), FormatAction.TOGGLE_BOLD, null);
        assertEquals(1, presenter.callCount);
    }

    @Test
    void executeWithOnlyACursorStillTogglesBold(){
        interactor.execute(new FormatTextInputData(5, 5, plain(), FormatAction.TOGGLE_BOLD, null));
        assertEquals(1, presenter.callCount);
        assertTrue(presenter.received.getNewStyle().isBold());
        assertEquals(5, presenter.received.getStart());
        assertEquals(5, presenter.received.getEnd());
    }

    @Test
    void newFontIsIgnoredWhenTheActionIsNotChangeFont(){
        run(plain(), FormatAction.TOGGLE_BOLD, "Lobster");
        assertEquals("Serif", presenter.received.getNewStyle().getFontFamily());
    }

    //Fake
    private static class FakeFontDataAccess implements FontDataAccessInterface{
        final List<String> requestedFonts = new ArrayList<>();
        private final List<String> events;

        FakeFontDataAccess(List<String> events){
            this.events = events;
        }

        @Override
        public List <String> getFontFamilies(){
            return Collections.emptyList();
        }

        @Override
        public boolean makeAvailable(String family){
            requestedFonts.add(family);
            events.add("makeAvailable:" + family);
            return true;
        }
    }

    private static class FakeFormatTextPresenter implements FormatTextOutputBoundary{
        FormatTextOutputData received = null;
        int callCount = 0;
        private final List<String> events;

        FakeFormatTextPresenter(List<String> events){
            this.events = events;
        }

        @Override
        public void prepareSuccessView(FormatTextOutputData outputData){
            received = outputData;
            callCount++;
            events.add("present");
        }
    }
}
