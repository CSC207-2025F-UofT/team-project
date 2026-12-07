
package use_case.routine.get;

import data_access.InMemoryRoutineRepository;
import entity.Routine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.routine.RoutineData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.AssertionsKt.assertNotNull;

public class GetRoutinesInteractorTest {
    private InMemoryRoutineRepository repository;
    private GetRoutinesInteractor interactor;
    private TestGetRoutinesPresenter outputBoundary;

    @BeforeEach
    void setup() {
        repository = new InMemoryRoutineRepository();
        outputBoundary = new TestGetRoutinesPresenter();
        interactor = new GetRoutinesInteractor(repository, outputBoundary);
    }

    @Test
    void testEmptyRoutines() {
        interactor.execute();
        assertTrue(outputBoundary.successCalled);
        assertTrue(outputBoundary.receivedOutputData.getRoutines().isEmpty());
    }

    @Test
    void testGetRoutines() {
        Routine routine1 = new Routine("1", "Chest Day");
        routine1.addExercise("Bench Press");
        routine1.addExercise("Flys");
        repository.save(routine1);

        Routine routine2 = new Routine("2", "Leggy Boys");
        routine2.addExercise("Squats");
        repository.save(routine2);

        interactor.execute();
        assertTrue(outputBoundary.successCalled);

        List<RoutineData> routines =
                outputBoundary.receivedOutputData.getRoutines();
        assertEquals(2, routines.size());

        RoutineData loadedRoutine1 = routines.stream()
                .filter(r -> r.getId().equals(routine1.getId()))
                .findFirst()
                .orElse(null);

        assertNotNull(loadedRoutine1);
        assertEquals(routine1.getId(), loadedRoutine1.getId());
        assertEquals(routine1.getName(), loadedRoutine1.getName());
        assertEquals(routine1.getExercises(), loadedRoutine1.getExercises());

        RoutineData loadedRoutine2 = routines.stream()
                .filter(r -> r.getId().equals(routine2.getId()))
                .findFirst()
                .orElse(null);

        assertNotNull(loadedRoutine2);
        assertEquals(routine2.getId(), loadedRoutine2.getId());
        assertEquals(routine2.getName(), loadedRoutine2.getName());
        assertEquals(routine2.getExercises(), loadedRoutine2.getExercises());
    }
}