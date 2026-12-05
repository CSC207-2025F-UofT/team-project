package view;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.ResumeViewTestSupport.button;
import static view.ResumeViewTestSupport.field;
import static view.ResumeViewTestSupport.labelText;

import interface_adapter.resume.CompletedResumeState;
import interface_adapter.resume.CompletedResumeViewModel;
import interface_adapter.resume.ResumeDraft;
import interface_adapter.resume.create_resume.CreateResumeController;
import interface_adapter.resume.import_resume.ImportResumeController;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import use_case.resume.create_resume.CreateResumeInputData;
import use_case.resume.import_resume.ImportResumeInputData;

class CompletedResumeViewTest {
  private static final byte[] PDF = SimpleResumePdfRenderer.render(ResumeDraft.empty());

  private final CompletedResumeViewModel viewModel = new CompletedResumeViewModel();
  private final CompletedResumeView view = new CompletedResumeView(viewModel);

  private void show(byte[] pdf, boolean imported) {
    CompletedResumeState state = new CompletedResumeState();
    state.setPdf(pdf);
    state.setName("Ann Lee Resume");
    state.setImported(imported);
    viewModel.setState(state);
    viewModel.notifyListeners();
  }

  @Test
  void savingWithoutResumeExplainsWhatToDo() {
    button(view, "Save Resume").doClick();

    assertTrue(labelText(view).contains("There is no resume to save."));
  }

  @Test
  void unconnectedSaveButtonsExplainThemselves() {
    show(PDF, false);
    button(view, "Save Resume").doClick();
    assertTrue(labelText(view).contains("Save is not connected yet."));

    show(PDF, true);
    button(view, "Save Resume").doClick();
    assertTrue(labelText(view).contains("Import is not connected yet."));
  }

  @Test
  void importedResumeIsSavedThroughTheImportUseCase() {
    AtomicReference<ImportResumeInputData> imported = new AtomicReference<>();
    AtomicReference<CreateResumeInputData> created = new AtomicReference<>();
    view.setImportResumeController(new ImportResumeController(imported::set));
    view.setCreateResumeController(new CreateResumeController(created::set));
    show(PDF, true);
    field(view, "Resume name").setText("Imported CV");

    button(view, "Save Resume").doClick();

    assertEquals("Imported CV", imported.get().getName());
    assertArrayEquals(PDF, imported.get().getPdf());
    assertNull(created.get());
    assertEquals("Imported CV", viewModel.getState().getName());
  }

  @Test
  void viewPdfOpensTheUnsavedResume() {
    AtomicReference<byte[]> opened = new AtomicReference<>();
    view.setPdfOpener(pdf -> {
      opened.set(pdf);
      return true;
    });
    show(PDF, false);

    button(view, "View PDF").doClick();

    assertArrayEquals(PDF, opened.get());
  }

  @Test
  void viewPdfReportsEveryProblem() {
    button(view, "View PDF").doClick();
    assertTrue(labelText(view).contains("No PDF is available to open."));

    show(PDF, false);
    view.setPdfOpener(pdf -> false);
    button(view, "View PDF").doClick();
    assertTrue(labelText(view).contains("Opening PDFs is not supported on this computer."));

    view.setPdfOpener(pdf -> {
      throw new IOException("disk full");
    });
    button(view, "View PDF").doClick();
    assertTrue(labelText(view).contains("Could not open the PDF."));
  }

  @Test
  void clearingTheReviewScreenRemovesThePreviewAndError() {
    show(PDF, false);
    CompletedResumeState empty = new CompletedResumeState();
    empty.setError(null);
    viewModel.setState(empty);

    viewModel.notifyListeners();

    assertEquals("", field(view, "Resume name").getText());
    assertEquals(CompletedResumeViewModel.VIEW_NAME, view.getViewName());
  }
}
