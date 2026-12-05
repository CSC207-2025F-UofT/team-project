package use_case.analysis;

import entity.StudentFactory;
import entity.Student;
import org.junit.jupiter.api.Test;
import use_case.course_analysis.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class AnalysisInteractorTest {

    private final StudentFactory factory = new StudentFactory();

    private Student student(List<String> courses, List<String> skills) {
        return factory.create(
                "alice", "pw", new ArrayList<>(courses), new ArrayList<>(skills), new ArrayList<>());
    }

    // ---------- Stubs ----------

    /** In-memory student store. */
    static class StubSkillDAO implements SkillDataAccessInterface {
        Student stored;
        int changeSkillsCalls = 0;

        StubSkillDAO(Student stored) {
            this.stored = stored;
        }

        @Override
        public Student get(String username) {
            return stored;
        }

        @Override
        public void changeSkills(Student student) {
            changeSkillsCalls++;
            stored = student;
        }
    }

    /** Returns canned descriptions/skills, or throws if configured to. */
    static class StubAnalysisDAO implements AnalysisDataAccessInterface {
        boolean shouldThrow = false;

        @Override
        public String getCourseDescription(String code) {
            if (shouldThrow) {
                throw new RuntimeException("API down");
            }
            return "desc-" + code;
        }

        @Override
        public ArrayList<String> getSkill(String description) {
            if (description.equals("desc-CSC207")) {
                return new ArrayList<>(Arrays.asList("Java", "Design Patterns"));
            }
            return new ArrayList<>(Arrays.asList("Java", "Algorithms")); // "Java" overlaps
        }
    }

    /** Records presenter calls and counts down a latch on each one. */
    static class StubPresenter implements AnalysisOutputBoundary {
        final List<AnalysisOutputData> successes = new CopyOnWriteArrayList<>();
        final List<String> failures = new CopyOnWriteArrayList<>();
        boolean switched = false;
        final CountDownLatch latch;

        StubPresenter(int expectedCalls) {
            latch = new CountDownLatch(expectedCalls);
        }

        @Override
        public void prepareSuccessView(AnalysisOutputData outputData) {
            successes.add(outputData);
            latch.countDown();
        }

        @Override
        public void prepareFailView(String error) {
            failures.add(error);
            latch.countDown();
        }

        @Override
        public void switchToLoggedInView() {
            switched = true;
        }
    }

    private AnalysisInteractor interactor(
            StubAnalysisDAO analysisDAO, StubSkillDAO skillDAO, StubPresenter presenter) {
        return new AnalysisInteractor(analysisDAO, skillDAO, presenter, factory);
    }

    // ---------- Tests ----------

    @Test
    void failsWhenUserNotLoggedIn() {
        StubPresenter presenter = new StubPresenter(1);
        StubSkillDAO skillDAO = new StubSkillDAO(null);

        interactor(new StubAnalysisDAO(), skillDAO, presenter)
                .execute(new AnalysisInputData("alice"));

        assertEquals(List.of("Please log in first."), presenter.failures);
        assertTrue(presenter.successes.isEmpty());
        assertEquals(0, skillDAO.changeSkillsCalls);
    }

    @Test
    void failsWhenCourseListEmpty() {
        StubPresenter presenter = new StubPresenter(1);
        StubSkillDAO skillDAO = new StubSkillDAO(student(List.of(), List.of()));

        interactor(new StubAnalysisDAO(), skillDAO, presenter)
                .execute(new AnalysisInputData("alice"));

        assertEquals(List.of("Course list cannot be empty"), presenter.failures);
        assertTrue(presenter.successes.isEmpty());
        assertEquals(0, skillDAO.changeSkillsCalls);
    }

    @Test
    void successShowsLoadingThenFinalSkills() throws InterruptedException {
        // 1 immediate "loading" view + 1 per course (1 course)
        StubPresenter presenter = new StubPresenter(2);
        StubSkillDAO skillDAO = new StubSkillDAO(student(List.of("CSC207"), List.of("Teamwork")));

        interactor(new StubAnalysisDAO(), skillDAO, presenter)
                .execute(new AnalysisInputData("alice"));

        assertTrue(presenter.latch.await(5, TimeUnit.SECONDS), "Timed out waiting for analysis");

        assertEquals(2, presenter.successes.size());
        assertTrue(presenter.failures.isEmpty());

        // First view: existing skills + loading marker
        assertEquals(
                List.of("Teamwork", "Loading Skills..."), presenter.successes.get(0).getSkills());

        // Second view: existing skills + newly discovered skills
        assertEquals(
                List.of("Teamwork", "Java", "Design Patterns"), presenter.successes.get(1).getSkills());

        assertEquals(1, skillDAO.changeSkillsCalls);
        assertEquals(
                List.of("Teamwork", "Java", "Design Patterns"), skillDAO.stored.getSkills());
    }

    @Test
    void duplicateSkillsAcrossCoursesAreNotAddedTwice() throws InterruptedException {
        // 1 loading view + 2 courses
        StubPresenter presenter = new StubPresenter(3);
        StubSkillDAO skillDAO =
                new StubSkillDAO(student(List.of("CSC207", "CSC236"), List.of()));

        interactor(new StubAnalysisDAO(), skillDAO, presenter)
                .execute(new AnalysisInputData("alice"));

        assertTrue(presenter.latch.await(5, TimeUnit.SECONDS), "Timed out waiting for analysis");

        List<String> finalSkills = skillDAO.stored.getSkills();
        assertEquals(List.of("Java", "Design Patterns", "Algorithms"), finalSkills);
        assertEquals(2, skillDAO.changeSkillsCalls);
    }

    @Test
    void runtimeExceptionTriggersFallbackAndFailView() throws InterruptedException {
        // loading view + fallback success view + fail view
        StubPresenter presenter = new StubPresenter(3);
        StubAnalysisDAO analysisDAO = new StubAnalysisDAO();
        analysisDAO.shouldThrow = true;
        StubSkillDAO skillDAO = new StubSkillDAO(student(List.of("CSC207"), List.of()));

        interactor(analysisDAO, skillDAO, presenter).execute(new AnalysisInputData("alice"));

        assertTrue(presenter.latch.await(5, TimeUnit.SECONDS), "Timed out waiting for failure");

        assertEquals(List.of("Could not analyze skills: API down"), presenter.failures);
        assertEquals(2, presenter.successes.size()); // loading view + fallback view
        assertEquals(0, skillDAO.changeSkillsCalls);
    }

    @Test
    void switchToLoggedInViewDelegatesToPresenter() {
        StubPresenter presenter = new StubPresenter(0);

        interactor(new StubAnalysisDAO(), new StubSkillDAO(null), presenter).switchToLoggedInView();

        assertTrue(presenter.switched);
    }
}