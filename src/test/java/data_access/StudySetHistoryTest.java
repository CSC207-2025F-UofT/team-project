package data_access;

import entity.Flashcard;
import entity.StudySet;
import java.util.List;
import org.junit.Test;
import use_case.cloud.SetSnapshot;

import static org.junit.Assert.*;

public class StudySetHistoryTest {
  @Test public void restoresSetIdentityOrderAndIndependentCardEdits() {
    InMemoryStudySetDataAccessObject repo = new InMemoryStudySetDataAccessObject();
    StudySet first = new StudySet("a", "One");
    StudySet second = new StudySet("b", "Two");
    repo.save("user", first);
    repo.save("user", second);
    repo.rename("user", "b", "Renamed");
    Flashcard card = new Flashcard("Question", "Answer");
    second.getCardsList().addCard(card);
    repo.move("user", "b", 0);
    repo.delete("user", "b");
    repo.undo("user");
    assertEquals("b", repo.summaries("user").get(0).id);
    assertSame(card, repo.getStudySetById("b").getCardsList().getCards().get(0));
    repo.undo("user");
    assertEquals("a", repo.summaries("user").get(0).id);
    repo.undo("user");
    assertEquals("Two", repo.getStudySetById("b").getName());
    repo.undo("user");
    assertNull(repo.getStudySetById("b"));
    repo.redo("user");
    assertSame(card, repo.getStudySetById("b").getCardsList().getCards().get(0));
    repo.redo("user");
    assertEquals("Renamed", repo.getStudySetById("b").getName());
    repo.rename("user", "b", "Different");
    assertFalse(repo.canRedo("user"));
    assertFalse(repo.canUndo("other"));
    repo.clear();
    assertFalse(repo.canUndo("user"));
  }

  @Test public void loadingDoesNotRecordCreationAndUndoRestoresSaveBaseline() throws Exception {
    InMemoryStudySetDataAccessObject repo = new InMemoryStudySetDataAccessObject();
    repo.install("user", new SetSnapshot("saved", "Saved", 3, List.of()));
    assertFalse(repo.canUndo("user"));
    repo.delete("user", "saved");
    repo.undo("user");
    assertFalse(repo.isDirty("user", "saved"));
    assertEquals(3, repo.local("user", "saved").revision);
  }
}
