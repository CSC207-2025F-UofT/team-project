package interface_adapter.resume;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ResumeStatesTest {
  @Test
  void builderStateDefaultsAreEmpty() {
    ResumeBuilderState state = new ResumeBuilderState();

    assertEquals(ResumeDraft.empty(), state.getDraft());
    assertTrue(state.getDraft().isBlank());
    assertEquals("", state.getError());
  }

  @Test
  void builderStateCopyKeepsDraftAndError() {
    ResumeDraft draft = new ResumeDraft(
        new ContactInfo("Ann Lee", "", "", "", ""), "Summary", null, null, "Java", null);
    ResumeBuilderState state = new ResumeBuilderState();
    state.setDraft(draft);
    state.setError("Oops");

    ResumeBuilderState copy = new ResumeBuilderState(state);
    state.setDraft(ResumeDraft.empty());
    state.setError("");

    assertEquals(draft, copy.getDraft());
    assertEquals("Oops", copy.getError());
  }

  @Test
  void builderStateTreatsNullAsEmpty() {
    ResumeBuilderState state = new ResumeBuilderState();
    state.setDraft(null);
    state.setError(null);

    assertEquals(ResumeDraft.empty(), state.getDraft());
    assertEquals("", state.getError());
  }

  @Test
  void completedStateCopyIsIndependent() {
    CompletedResumeState state = new CompletedResumeState();
    state.setId("r1");
    state.setName("Name");
    state.setDate(LocalDate.of(2026, 1, 1));
    state.setError("e");
    state.setPdf(new byte[] {1, 2});
    state.setImported(true);

    CompletedResumeState copy = new CompletedResumeState(state);
    state.setPdf(new byte[] {9});
    state.setImported(false);

    assertEquals("r1", copy.getId());
    assertEquals("Name", copy.getName());
    assertEquals(LocalDate.of(2026, 1, 1), copy.getDate());
    assertEquals("e", copy.getError());
    assertArrayEquals(new byte[] {1, 2}, copy.getPdf());
    assertTrue(copy.isImported());
    assertNull(new CompletedResumeState(new CompletedResumeState()).getPdf());
  }

  @Test
  void savedStateCopiesResumeList() {
    SavedResumeRow resume = new SavedResumeRow("r1", "A", "Jan 1, 2026", new byte[] {1});
    List<SavedResumeRow> source = new ArrayList<>(List.of(resume));

    SavedResumeState state = new SavedResumeState();
    state.setResumes(source);
    source.clear();
    assertEquals(1, state.getResumes().size());

    state.getResumes().clear();
    assertEquals(1, state.getResumes().size());

    SavedResumeState copy = new SavedResumeState(state);
    state.setResumes(new ArrayList<>());
    assertEquals(1, copy.getResumes().size());
    assertTrue(new SavedResumeState().getResumes().isEmpty());
  }
}