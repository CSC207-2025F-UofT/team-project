package interface_adapter.resume;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Resume;
import entity.User;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ResumeStatesTest {
  @Test
  void builderStateDefaultsAreEmpty() {
    ResumeBuilderState state = new ResumeBuilderState();

    assertEquals("", state.getName());
    assertEquals("", state.getExperience());
    assertEquals("", state.getEducation());
    assertEquals("", state.getSkills());
    assertEquals("", state.getError());
    assertNull(state.getPdf());
  }

  @Test
  void builderStateCopyIsIndependent() {
    ResumeBuilderState state = new ResumeBuilderState();
    state.setName("Name");
    state.setExperience("Exp");
    state.setEducation("Edu");
    state.setSkills("Skills");
    state.setError("Oops");
    state.setPdf(new byte[] {1, 2});

    ResumeBuilderState copy = new ResumeBuilderState(state);
    state.getPdf()[0] = 9;
    state.setPdf(new byte[] {7});

    assertEquals("Name", copy.getName());
    assertEquals("Exp", copy.getExperience());
    assertEquals("Edu", copy.getEducation());
    assertEquals("Skills", copy.getSkills());
    assertEquals("Oops", copy.getError());
    assertArrayEquals(new byte[] {1, 2}, copy.getPdf());
    assertNotSame(copy.getPdf(), copy.getPdf());
  }

  @Test
  void builderStateCopyHandlesNullPdf() {
    assertNull(new ResumeBuilderState(new ResumeBuilderState()).getPdf());
  }

  @Test
  void completedStateCopyIsIndependent() {
    CompletedResumeState state = new CompletedResumeState();
    state.setId("r1");
    state.setName("Name");
    state.setDate(LocalDate.of(2026, 1, 1));
    state.setError("e");
    state.setPdf(new byte[] {1, 2});

    CompletedResumeState copy = new CompletedResumeState(state);
    state.setPdf(new byte[] {9});

    assertEquals("r1", copy.getId());
    assertEquals("Name", copy.getName());
    assertEquals(LocalDate.of(2026, 1, 1), copy.getDate());
    assertEquals("e", copy.getError());
    assertArrayEquals(new byte[] {1, 2}, copy.getPdf());
    assertNull(new CompletedResumeState(new CompletedResumeState()).getPdf());
  }

  @Test
  void savedStateCopiesResumeList() {
    User owner = new User("u1", "Ann", "ann@example.com");
    Resume resume = new Resume("r1", owner, "A", LocalDate.of(2026, 1, 1), new byte[] {1});
    List<Resume> source = new ArrayList<>(List.of(resume));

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