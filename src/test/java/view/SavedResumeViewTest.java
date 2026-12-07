package view;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.ResumeViewTestSupport.all;
import static view.ResumeViewTestSupport.button;
import static view.ResumeViewTestSupport.labelText;

import interface_adapter.resume.SavedResumeRow;
import interface_adapter.resume.SavedResumeState;
import interface_adapter.resume.SavedResumeViewModel;
import interface_adapter.resume.delete_resume.DeleteResumeController;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JList;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;
import use_case.resume.delete_resume.DeleteResumeInputData;

class SavedResumeViewTest {
  private static final SavedResumeRow RESUME =
      new SavedResumeRow("r1", "Fall 2026", "Sep 1, 2026", new byte[] {7});

  private final SavedResumeViewModel viewModel = new SavedResumeViewModel();
  private final SavedResumeView view = new SavedResumeView(viewModel);
  private final AtomicReference<String> question = new AtomicReference<>();
  private final AtomicReference<DeleteResumeInputData> deleted = new AtomicReference<>();

  @SuppressWarnings("unchecked")
  private JList<SavedResumeRow> list() {
    return all(view, JList.class).get(0);
  }

  private void showOneResumeSelected() {
    SavedResumeState state = new SavedResumeState();
    state.setResumes(List.of(RESUME));
    viewModel.setState(state);
    viewModel.notifyListeners();
    list().setSelectedIndex(0);
  }

  @Test
  void buttonsNeedSelection() {
    showOneResumeSelected();
    assertTrue(button(view, "Delete").isEnabled());

    list().clearSelection();

    assertFalse(button(view, "View PDF").isEnabled());
    assertFalse(button(view, "Delete").isEnabled());
  }

  @Test
  void viewAndDeleteWithoutSelectionAskForOne() {
    view.actionPerformed(new ActionEvent(button(view, "View PDF"), 0, ""));
    assertTrue(labelText(view).contains("Please select a resume first."));

    view.setDeleteResumeController(new DeleteResumeController(deleted::set));
    view.actionPerformed(new ActionEvent(button(view, "Delete"), 0, ""));
    assertTrue(labelText(view).contains("Please select a resume first."));
    assertNull(deleted.get());
  }

  @Test
  void viewPdfAndDoubleClickOpenTheSelectedResume() {
    AtomicReference<byte[]> opened = new AtomicReference<>();
    view.setPdfOpener(pdf -> {
      opened.set(pdf);
      return true;
    });
    showOneResumeSelected();

    button(view, "View PDF").doClick();
    assertArrayEquals(new byte[] {7}, opened.get());

    opened.set(null);
    MouseEvent doubleClick = new MouseEvent(list(), MouseEvent.MOUSE_CLICKED, 0, 0, 5, 5, 2,
        false);
    for (MouseListener listener : list().getMouseListeners()) {
      listener.mouseClicked(doubleClick);
    }
    assertArrayEquals(new byte[] {7}, opened.get());
  }

  @Test
  void singleClickDoesNotOpen() {
    AtomicReference<byte[]> opened = new AtomicReference<>();
    view.setPdfOpener(pdf -> {
      opened.set(pdf);
      return true;
    });
    showOneResumeSelected();

    MouseEvent click = new MouseEvent(list(), MouseEvent.MOUSE_CLICKED, 0, 0, 5, 5, 1, false);
    for (MouseListener listener : list().getMouseListeners()) {
      listener.mouseClicked(click);
    }

    assertNull(opened.get());
  }

  @Test
  void viewPdfReportsWhenItCannotOpen() {
    showOneResumeSelected();

    view.setPdfOpener(pdf -> false);
    button(view, "View PDF").doClick();
    assertTrue(labelText(view).contains("Opening PDFs is not supported on this computer."));

    view.setPdfOpener(pdf -> {
      throw new IOException("no viewer");
    });
    button(view, "View PDF").doClick();
    assertTrue(labelText(view).contains("Could not open the selected PDF."));
  }

  @Test
  void deleteNeedsController() {
    showOneResumeSelected();

    button(view, "Delete").doClick();

    assertTrue(labelText(view).contains("Delete resume controller is not set."));
  }

  @Test
  void deleteOnlyHappensAfterTheStudentConfirms() {
    view.setDeleteResumeController(new DeleteResumeController(deleted::set));
    view.setDeleteConfirmation(text -> {
      question.set(text);
      return false;
    });
    showOneResumeSelected();

    button(view, "Delete").doClick();
    assertEquals("Are you sure you want to delete this resume?", question.get());
    assertNull(deleted.get());

    view.setDeleteConfirmation(text -> true);
    button(view, "Delete").doClick();
    assertEquals("r1", deleted.get().getId());
  }

  @Test
  void showsTheSavedResumesTitle() {
    assertTrue(labelText(view).contains(SavedResumeViewModel.TITLE_LABEL));
  }

  @Test
  void resumeBuilderButtonRunsTheWiredAction() {
    AtomicReference<Boolean> opened = new AtomicReference<>(false);
    button(view, "Resume Builder").doClick();
    view.setOnOpenBuilder(() -> opened.set(true));
    button(view, "Resume Builder").doClick();

    assertTrue(opened.get());
    assertEquals(SavedResumeViewModel.VIEW_NAME, view.getViewName());
  }

  @Test
  void cardsShowNameAndDateAndHighlightTheSelection() {
    JList<SavedResumeRow> list = list();
    Component selected =
        list.getCellRenderer().getListCellRendererComponent(list, RESUME, 0, true, false);
    String selectedText = labelText((JPanel) selected);
    Component plain =
        list.getCellRenderer().getListCellRendererComponent(list, RESUME, 0, false, false);

    assertTrue(selectedText.contains("Fall 2026"));
    assertTrue(selectedText.contains("Sep 1, 2026"));
    assertSame(selected, plain);
    assertEquals(list.getBackground(), plain.getBackground());
  }
}
