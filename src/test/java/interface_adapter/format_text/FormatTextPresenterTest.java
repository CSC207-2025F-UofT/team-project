package interface_adapter.format_text;

import entity.TextStyle;
import interface_adapter.editor.EditorViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.format_text.FormatAction;
import use_case.format_text.FormatTextOutputData;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for FormatTextPresenter: only the changed attribute is applied to the view model,
 * the toolbar style is updated, and the listener is notified once
 */
public class FormatTextPresenterTest {
    private EditorViewModel viewModel;
    private FormatTextPresenter presenter;

    @BeforeEach
    void setUp(){
        viewModel = new EditorViewModel();
        presenter = new FormatTextPresenter(viewModel);
    }

    private FormatTextOutputData output(TextStyle style, FormatAction action){
        return new FormatTextOutputData(2, 7, style, action);
    }

    //Bold
    @Test
    void toggleBoldAppliesOnlyBold(){
        presenter.prepareSuccessView(output(new TextStyle(true, true, "Roboto"), FormatAction.TOGGLE_BOLD));
        assertEquals(Boolean.TRUE, viewModel.getApplyBold());
        assertNull(viewModel.getApplyItalic());
        assertNull(viewModel.getApplyFont());
    }

    @Test
    void toggleBoldCanTurnBoldOff(){
        presenter.prepareSuccessView(output(new TextStyle(false, true, "Roboto"), FormatAction.TOGGLE_BOLD));
        assertEquals(Boolean.FALSE, viewModel.getApplyBold());
    }

    //Italic
    @Test
    void toggleItalicAppliesOnlyItalic(){
        presenter.prepareSuccessView(output(new TextStyle(true, true, "Roboto"), FormatAction.TOGGLE_ITALIC));
        assertEquals(Boolean.TRUE, viewModel.getApplyItalic());
        assertNull(viewModel.getApplyBold());
        assertNull(viewModel.getApplyFont());
    }

    @Test
    void toggleItalicCanTurnItalicOff(){
        presenter.prepareSuccessView(output(new TextStyle(true, false, "Roboto"), FormatAction.TOGGLE_ITALIC));
        assertEquals(Boolean.FALSE, viewModel.getApplyItalic());
    }

    //Font
    @Test
    void changeFontAppliesOnlyTheFont(){
        presenter.prepareSuccessView(output(new TextStyle(true, true, "Lobster"), FormatAction.CHANGE_FONT));
        assertEquals("Lobster", viewModel.getApplyFont());
        assertNull(viewModel.getApplyBold());
        assertNull(viewModel.getApplyItalic());
    }

    //Report style
    @Test
    void reportStyleAppliesNothing(){
        presenter.prepareSuccessView(output(new TextStyle(true, true, "Roboto"), FormatAction.REPORT_STYLE));
        assertNull(viewModel.getApplyBold());
        assertNull(viewModel.getApplyItalic());
        assertNull(viewModel.getApplyFont());
    }

    @Test
    void reportStyleStillUpdatesTheToolbarStyle(){
        presenter.prepareSuccessView(output(new TextStyle(true, false, "Roboto"), FormatAction.REPORT_STYLE));
        TextStyle shown = viewModel.getShownStyle();
        assertTrue(shown.isBold());
        assertFalse(shown.isItalic());
        assertEquals("Roboto", shown.getFontFamily());
    }

    // Shared behavior
    @Test
    void shownStyleIsTheFullNewStyleForEveryAction(){
        for (FormatAction action : FormatAction.values()){
            TextStyle style = new TextStyle(true, true, "Roboto");
            presenter.prepareSuccessView(output(style, action));
            assertSame(style, viewModel.getShownStyle());
        }
    }

    @Test
    void presenterPassesTheSelectionRangeToTheViewModel(){
        presenter.prepareSuccessView(output(new TextStyle(true, false, "Serif"), FormatAction.TOGGLE_BOLD));
        assertEquals(2, viewModel.getStart());
        assertEquals(7, viewModel.getEnd());
    }

    @Test
    void presenterNotifiesTheListenerOnceAboutTheFormatChange(){
        CountingListener listener = new CountingListener();
        viewModel.setListener(listener);
        presenter.prepareSuccessView(output(new TextStyle(true, false, "Serif"), FormatAction.TOGGLE_BOLD));
        assertEquals(1, listener.formatChangedCount);
    }

    @Test
    void presenterDoesNotNotifyTheListenerAboutFonts(){
        CountingListener listener = new CountingListener();
        viewModel.setListener(listener);
        presenter.prepareSuccessView(output(new TextStyle(true, false, "Serif"), FormatAction.TOGGLE_BOLD));
        assertEquals(0, listener.fontsLoadedCount);
    }

    @Test
    void presenterWorksWhenNoListenerIsRegistered(){
        assertDoesNotThrow(() -> presenter.prepareSuccessView(output(new TextStyle(true, false, "Serif"), FormatAction.TOGGLE_BOLD)));
    }

    @Test
    void newResultReplacesThePreviousOne(){
        presenter.prepareSuccessView(output(new TextStyle(true, false, "Serif"), FormatAction.TOGGLE_BOLD));
        presenter.prepareSuccessView(output(new TextStyle(true, false, "Lobster"), FormatAction.CHANGE_FONT));
        assertNull(viewModel.getApplyBold());
        assertEquals("Lobster", viewModel.getApplyFont());
    }

    private static class CountingListener implements EditorViewModel.Listener{
        int formatChangedCount = 0, fontsLoadedCount = 0;

        @Override
        public void onFormatChanged(){
            formatChangedCount++;
        }

        @Override
        public void onFontsLoaded(){
            fontsLoadedCount++;
        }
    }
}
