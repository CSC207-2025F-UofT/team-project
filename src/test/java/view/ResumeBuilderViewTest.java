package view;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.ResumeViewTestSupport.all;
import static view.ResumeViewTestSupport.button;
import static view.ResumeViewTestSupport.field;
import static view.ResumeViewTestSupport.fullDraft;
import static view.ResumeViewTestSupport.labelText;

import interface_adapter.resume.CertificationEntry;
import interface_adapter.resume.ContactInfo;
import interface_adapter.resume.ResumeBuilderState;
import interface_adapter.resume.ResumeBuilderViewModel;
import interface_adapter.resume.ResumeDraft;
import java.awt.Rectangle;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ResumeBuilderViewTest {
  private final ResumeBuilderViewModel viewModel = new ResumeBuilderViewModel();
  private final ResumeBuilderView view = new ResumeBuilderView(viewModel);

  @TempDir
  private Path directory;

  @Test
  void unconnectedButtonsExplainThemselves() {
    field(view, "Full name").setText("Ann Lee");

    button(view, "Generate Resume").doClick();
    assertTrue(labelText(view).contains("Generate is not connected yet."));

    button(view, "Import PDF").doClick();
    assertTrue(labelText(view).contains("Import is not connected yet."));
  }

  @Test
  void importReadsTheChosenFileAndSuggestsItsNameWithoutExtension() throws Exception {
    Path file = directory.resolve("Fall Resume.PDF");
    Files.write(file, new byte[] {1, 2, 3});
    AtomicReference<byte[]> bytes = new AtomicReference<>();
    AtomicReference<String> name = new AtomicReference<>();
    view.setOnImport((pdf, suggested) -> {
      bytes.set(pdf);
      name.set(suggested);
    });
    view.setPdfChooser(file::toFile);

    button(view, "Import PDF").doClick();

    assertArrayEquals(new byte[] {1, 2, 3}, bytes.get());
    assertEquals("Fall Resume", name.get());
  }

  @Test
  void cancellingTheFileChooserImportsNothing() {
    AtomicReference<byte[]> bytes = new AtomicReference<>();
    view.setOnImport((pdf, suggested) -> bytes.set(pdf));
    view.setPdfChooser(() -> null);

    button(view, "Import PDF").doClick();

    assertNull(bytes.get());
  }

  @Test
  void unreadableChosenFileShowsAnError() {
    AtomicReference<byte[]> bytes = new AtomicReference<>();
    view.setOnImport((pdf, suggested) -> bytes.set(pdf));
    view.setPdfChooser(() -> directory.resolve("missing.pdf").toFile());

    button(view, "Import PDF").doClick();

    assertNull(bytes.get());
    assertTrue(labelText(view).contains("Could not read the selected PDF."));
  }

  @Test
  void generateIsBlockedWhenThePdfCannotDrawSomeCharacters() {
    AtomicReference<byte[]> generated = new AtomicReference<>();
    view.setOnGenerate((pdf, suggested) -> generated.set(pdf));
    field(view, "Full name").setText("李明");

    button(view, "Generate Resume").doClick();

    assertNull(generated.get());
    assertTrue(labelText(view).contains("These characters can't be shown in the PDF: 李 明."));
  }

  @Test
  void characterWarningAppearsWhileTypingAndClearsOnceFixed() {
    field(view, "Full name").setText("Ann 李");
    view.refreshPreviewNow();
    assertTrue(labelText(view).contains("can't be shown in the PDF: 李."));

    field(view, "Full name").setText("Ann Li");
    view.refreshPreviewNow();
    assertFalse(labelText(view).contains("can't be shown"));
  }

  @Test
  void characterWarningDoesNotHideOtherErrors() {
    button(view, "Generate Resume").doClick();
    view.refreshPreviewNow();

    assertTrue(labelText(view).contains("Please enter your full name."));
  }

  @Test
  void characterWarningListsOnlySomeCharacters() {
    String warning = ResumeBuilderView.characterWarning(
        List.of("一", "二", "三", "四", "五", "六", "七", "八", "九", "十"));

    assertTrue(warning.contains("一 二 三 四 五 六 七 八 and others."));
    assertFalse(warning.contains("九"));
  }

  @Test
  void renderingFailureIsReportedInsteadOfCrashing() {
    AtomicReference<byte[]> generated = new AtomicReference<>();
    view.setOnGenerate((pdf, suggested) -> generated.set(pdf));
    view.setRenderer(draft -> {
      throw new IllegalStateException("no fonts");
    });
    field(view, "Full name").setText("Ann Lee");

    button(view, "Generate Resume").doClick();
    view.refreshPreviewNow();

    assertNull(generated.get());
    assertTrue(labelText(view).contains("Could not build the resume PDF. Please try again."));
    assertEquals("The preview could not be drawn.", previewPanel().getPreviewText());
  }

  @Test
  void livePreviewShowsThePdfOnceSomethingIsTyped() {
    view.refreshPreviewNow();
    assertEquals(0, previewPanel().getPageCount());

    field(view, "Full name").setText("Ann Lee");
    view.refreshPreviewNow();

    assertEquals(1, previewPanel().getPageCount());
  }

  @Test
  void loadsEveryEntryFromTheViewModel() {
    ResumeBuilderState state = new ResumeBuilderState();
    state.setDraft(fullDraft());
    viewModel.setState(state);
    viewModel.notifyListeners();

    assertEquals("Ann Lee", field(view, "Full name").getText());
    assertEquals("Built things", field(view, "What you did (one per line)").getText());
    assertEquals("UofT", field(view, "School or university").getText());
    assertEquals("AWS", field(view, "Certification name").getText());
    assertEquals(fullDraft(), view.readDraft());
  }

  @Test
  void reloadsWhenOnlyTheLastSectionDiffers() {
    ResumeBuilderState state = new ResumeBuilderState();
    state.setDraft(fullDraft());
    viewModel.setState(state);
    viewModel.notifyListeners();
    ResumeDraft draft = fullDraft();
    ResumeDraft changed = new ResumeDraft(draft.getContact(), draft.getSummary(),
        draft.getExperience(), draft.getEducation(), draft.getSkills(),
        List.of(new CertificationEntry("Azure", "", "", "")));

    state.setDraft(changed);
    viewModel.notifyListeners();

    assertEquals("Azure", field(view, "Certification name").getText());
  }

  @Test
  void anErrorWithTheSameDraftKeepsWhatWasTyped() {
    field(view, "Full name").setText("Ann Lee");
    ResumeBuilderState state = new ResumeBuilderState();
    state.setDraft(new ResumeDraft(
        new ContactInfo("Ann Lee", "", "", "", ""), "", null, null, "", null));
    state.setError("Something to fix");
    viewModel.setState(state);

    viewModel.notifyListeners();

    assertTrue(labelText(view).contains("Something to fix"));
    assertEquals("Ann Lee", field(view, "Full name").getText());
  }

  @Test
  void attributeOnlyDocumentChangesStillRefreshTheDraft() {
    JTextField name = (JTextField) field(view, "Full name");
    name.setText("Ann Lee");
    DocumentListener[] listeners = ((AbstractDocument) name.getDocument()).getDocumentListeners();
    for (DocumentListener listener : listeners) {
      if (listener.getClass().getName().startsWith(ResumeBuilderView.class.getName())) {
        listener.changedUpdate(null);
      }
    }

    assertEquals("Ann Lee", viewModel.getState().getDraft().getContact().getFullName());
  }

  @Test
  void formScrollsVerticallyAndFitsTheWidth() {
    Scrollable form = all(view, Scrollable.class).stream()
        .filter(component -> component.getClass().getSimpleName().equals("FormPanel"))
        .findFirst().orElseThrow();
    Rectangle visible = new Rectangle(0, 0, 300, 200);

    assertTrue(form.getPreferredScrollableViewportSize().height > 0);
    assertEquals(16, form.getScrollableUnitIncrement(visible, SwingConstants.VERTICAL, 1));
    assertEquals(200, form.getScrollableBlockIncrement(visible, SwingConstants.VERTICAL, 1));
    assertEquals(300, form.getScrollableBlockIncrement(visible, SwingConstants.HORIZONTAL, 1));
    assertTrue(form.getScrollableTracksViewportWidth());
    assertFalse(form.getScrollableTracksViewportHeight());
    assertEquals(ResumeBuilderViewModel.VIEW_NAME, view.getViewName());
  }

  private ResumePreviewPanel previewPanel() {
    return all(view, ResumePreviewPanel.class).get(0);
  }
}
