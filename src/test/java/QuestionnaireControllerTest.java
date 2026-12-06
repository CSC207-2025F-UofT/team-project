import interface_adapter.questionnaire.QuestionnaireController;
import org.junit.jupiter.api.Test;
import use_case.questionnaire.QuestionnaireInputBoundary;
import static org.junit.jupiter.api.Assertions.*;

class QuestionnaireControllerTest {
    private static class FakeInteractor implements QuestionnaireInputBoundary {
        int reloads;
        String destination;
        public void reloadOptions() { reloads++; }
        public void switchTo(String viewName) { destination = viewName; }
    }

    @Test
    void reloadOptionsDelegatesToInteractor() {
        FakeInteractor fake = new FakeInteractor();
        new QuestionnaireController(fake).reloadOptions();
        assertEquals(1, fake.reloads);
    }

    @Test
    void switchToDelegatesDestination() {
        FakeInteractor fake = new FakeInteractor();
        new QuestionnaireController(fake).switchTo("closet");
        assertEquals("closet", fake.destination);
    }
}
