package use_case.workout_history;

import entity.Exercise;
import entity.Workout;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WorkoutHistoryInteractorTest {

    // mock date and time
    private static final LocalDateTime NOV_10 = LocalDateTime.of(2026, 11, 10, 7, 0);
    private static final LocalDateTime NOV_15 = LocalDateTime.of(2026, 11, 15, 18, 0);
    private static final LocalDateTime NOV_20 = LocalDateTime.of(2026, 11, 20, 18, 30);

    // mock workout with exercises
    private static final Workout OLD_PUSH = new Workout("Push Day", NOV_10, List.of(
            new Exercise("Bench Press", NOV_10.plusMinutes(5), 3, 8, 55.0),
            new Exercise("Overhead Press", NOV_10.plusMinutes(20), 3, 10, 30.0)));

    private static final Workout MORNING_RUN = new Workout("Morning Run", NOV_15, List.of(
            new Exercise("Treadmill", NOV_15.plusMinutes(1), 1, 30, 5.5)));

    private static final Workout NEW_PUSH = new Workout("Push Day", NOV_20, List.of(
            new Exercise("Bench Press", NOV_20.plusMinutes(5), 4, 6, 62.5)));

    // mock dao
    private static WorkoutHistoryDataAccessInterface sampleDao() {
        return new WorkoutHistoryDataAccessInterface() {
            @Override
            public List<Workout> getAllWorkouts() {
                return List.of(MORNING_RUN, NEW_PUSH, OLD_PUSH);
            }

            @Override
            public void saveWorkout(Workout workout) {
                // No action needed for this test.
            }
        };
    }

    // mock dao failure to test exceptions
    private static WorkoutHistoryDataAccessInterface failingDao() {
        return new WorkoutHistoryDataAccessInterface() {
            @Override
            public List<Workout> getAllWorkouts() {
                throw new WorkoutHistoryDataAccessException("disk error");
            }

            @Override
            public void saveWorkout(Workout workout) {
                throw new WorkoutHistoryDataAccessException("disk error");
            }
        };
    }

    // ### Test on requestHistory() ###

    @Test
    void requestHistoryAscendingSortsOldestFirst() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayHistory(WorkoutHistoryOutputData outputData) {
                called[0] = true;
                List<WorkoutEntry> history = outputData.getHistory();
                assertEquals(3, history.size());
                assertEquals(NOV_10, history.get(0).getDate());
                assertEquals(NOV_15, history.get(1).getDate());
                assertEquals(NOV_20, history.get(2).getDate());
            }
        };
        new WorkoutHistoryInteractor(sampleDao(), presenter)
                .requestHistory(new WorkoutHistoryInputData("", true));
        assertTrue(called[0], "displayHistory was not called");
    }

    @Test
    void requestHistoryDescendingSortsNewestFirst() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayHistory(WorkoutHistoryOutputData outputData) {
                called[0] = true;
                List<WorkoutEntry> history = outputData.getHistory();
                assertEquals(NOV_20, history.get(0).getDate());
                assertEquals(NOV_15, history.get(1).getDate());
                assertEquals(NOV_10, history.get(2).getDate());
            }
        };
        new WorkoutHistoryInteractor(sampleDao(), presenter)
                .requestHistory(new WorkoutHistoryInputData("", false));
        assertTrue(called[0], "displayHistory was not called");
    }

    @Test
    void requestHistorySearchMatchesWorkoutNameIgnoringCase() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayHistory(WorkoutHistoryOutputData outputData) {
                called[0] = true;
                List<WorkoutEntry> history = outputData.getHistory();
                assertEquals(2, history.size());
                assertEquals("Push Day", history.get(0).getName());
                assertEquals("Push Day", history.get(1).getName());
            }
        };
        new WorkoutHistoryInteractor(sampleDao(), presenter)
                .requestHistory(new WorkoutHistoryInputData("push", true));
        assertTrue(called[0], "displayHistory was not called");
    }

    @Test
    void requestHistorySearchMatchesExerciseNameAndReturnsWholeWorkout() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayHistory(WorkoutHistoryOutputData outputData) {
                called[0] = true;
                List<WorkoutEntry> history = outputData.getHistory();
                assertEquals(1, history.size());
                assertEquals("Morning Run", history.get(0).getName());
            }
        };
        new WorkoutHistoryInteractor(sampleDao(), presenter)
                .requestHistory(new WorkoutHistoryInputData("TREAD", false));
        assertTrue(called[0], "displayHistory was not called");
    }

    @Test
    void requestHistoryNoMatchGivesEmptyListNotError() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayHistory(WorkoutHistoryOutputData outputData) {
                called[0] = true;
                assertTrue(outputData.getHistory().isEmpty());
            }
        };
        new WorkoutHistoryInteractor(sampleDao(), presenter)
                .requestHistory(new WorkoutHistoryInputData("yoga", true));
        assertTrue(called[0], "displayHistory was not called");
    }

    @Test
    void requestHistoryCopiesAllExerciseFields() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayHistory(WorkoutHistoryOutputData outputData) {
                called[0] = true;
                WorkoutEntry oldest = outputData.getHistory().get(0);
                assertEquals("Push Day", oldest.getName());
                assertEquals(List.of(
                                new ExerciseEntry("Bench Press", NOV_10.plusMinutes(5), 3, 8, 55.0),
                                new ExerciseEntry("Overhead Press", NOV_10.plusMinutes(20), 3, 10, 30.0)),
                        oldest.getExercises());
                assertFalse(outputData.getActivityToModify().isPresent());
            }
        };
        new WorkoutHistoryInteractor(sampleDao(), presenter)
                .requestHistory(new WorkoutHistoryInputData("", true));
        assertTrue(called[0], "displayHistory was not called");
    }

    @Test
    void requestHistoryStorageFailureShowsError() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayError(String errorMessage) {
                called[0] = true;
                assertEquals(WorkoutHistoryInteractor.LOAD_FAILED_MESSAGE, errorMessage);
            }
        };
        new WorkoutHistoryInteractor(failingDao(), presenter)
                .requestHistory(new WorkoutHistoryInputData("", true));
        assertTrue(called[0], "displayError was not called");
    }

    // ### Test on modifyHistory() ###

    @Test
    void modifyHistoryFindsWorkoutByExactName() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayActivityToModify(WorkoutHistoryOutputData outputData) {
                called[0] = true;
                ActivityTuple tuple = outputData.getActivityToModify().orElseThrow();
                assertEquals("Morning Run", tuple.getActivityName());
                assertEquals(NOV_15, tuple.getDate());
                assertEquals(ActivityTuple.ACTIVITY_TYPE_WORKOUT, tuple.getActivityType());
                assertTrue(outputData.getHistory().isEmpty());
            }
        };
        new WorkoutHistoryInteractor(sampleDao(), presenter)
                .modifyHistory(new WorkoutHistoryInputData("Morning Run", true));
        assertTrue(called[0], "displayActivityToModify was not called");
    }

    @Test
    void modifyHistoryFindsExerciseIgnoringCase() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayActivityToModify(WorkoutHistoryOutputData outputData) {
                called[0] = true;
                assertEquals(new ActivityTuple("Overhead Press", NOV_10.plusMinutes(20), "exercise"),
                        outputData.getActivityToModify().orElseThrow());
            }
        };
        new WorkoutHistoryInteractor(sampleDao(), presenter)
                .modifyHistory(new WorkoutHistoryInputData("overhead PRESS", true));
        assertTrue(called[0], "displayActivityToModify was not called");
    }

    @Test
    void modifyHistoryAscendingPicksOldestOfSeveralMatches() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayActivityToModify(WorkoutHistoryOutputData outputData) {
                called[0] = true;
                assertEquals(NOV_10.plusMinutes(5), outputData.getActivityToModify().orElseThrow().getDate());
            }
        };
        new WorkoutHistoryInteractor(sampleDao(), presenter)
                .modifyHistory(new WorkoutHistoryInputData("Bench Press", true));
        assertTrue(called[0], "displayActivityToModify was not called");
    }

    @Test
    void modifyHistoryDescendingPicksNewestOfSeveralMatches() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayActivityToModify(WorkoutHistoryOutputData outputData) {
                called[0] = true;
                assertEquals(NOV_20, outputData.getActivityToModify().orElseThrow().getDate());
            }
        };
        new WorkoutHistoryInteractor(sampleDao(), presenter)
                .modifyHistory(new WorkoutHistoryInputData("Push Day", false));
        assertTrue(called[0], "displayActivityToModify was not called");
    }

    @Test
    void modifyHistoryPartialNameIsNotFound() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayError(String errorMessage) {
                called[0] = true;
                assertEquals(String.format(WorkoutHistoryInteractor.NOT_FOUND_MESSAGE_FORMAT, "Bench"), errorMessage);
            }
        };
        new WorkoutHistoryInteractor(sampleDao(), presenter)
                .modifyHistory(new WorkoutHistoryInputData("Bench", true));
        assertTrue(called[0], "displayError was not called");
    }

    @Test
    void modifyHistoryBlankNameShowsErrorWithoutReadingStorage() {
        boolean[] called = {false};
        WorkoutHistoryDataAccessInterface daoThatMustNotBeRead =
                new WorkoutHistoryDataAccessInterface() {
                    @Override
                    public List<Workout> getAllWorkouts() {
                        throw new AssertionError("storage should not be read");
                    }

                    @Override
                    public void saveWorkout(Workout workout) {
                        throw new AssertionError("storage should not be read");
                    }
                };
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayError(String errorMessage) {
                called[0] = true;
                assertEquals(WorkoutHistoryInteractor.MISSING_TARGET_MESSAGE, errorMessage);
            }
        };
        new WorkoutHistoryInteractor(daoThatMustNotBeRead, presenter)
                .modifyHistory(new WorkoutHistoryInputData("   ", true));
        assertTrue(called[0], "displayError was not called");
    }

    @Test
    void modifyHistoryStorageFailureShowsError() {
        boolean[] called = {false};
        WorkoutHistoryOutputBoundary presenter = new FailingPresenter() {
            @Override
            public void displayError(String errorMessage) {
                called[0] = true;
                assertEquals(WorkoutHistoryInteractor.LOAD_FAILED_MESSAGE, errorMessage);
            }
        };
        new WorkoutHistoryInteractor(failingDao(), presenter)
                .modifyHistory(new WorkoutHistoryInputData("Push Day", true));
        assertTrue(called[0], "displayError was not called");
    }

    // ### Test on input and output ###

    @Test
    void inputDataTrimsSearchAndTreatsNullFilterAsDescending() {
        WorkoutHistoryInputData data = new WorkoutHistoryInputData("  Push Day  ", null);

        assertEquals("Push Day", data.getSearchParameter());
        assertFalse(data.getFilterParameter());
    }

    @Test
    void activityTuplePrintsAsNameDateType() {
        assertEquals("([Push Day: 2026-11-20T18:30], workout)",
                new ActivityTuple("Push Day", NOV_20, "workout").toString());
    }

    @Test
    void activityTupleRejectsUnknownType() {
        assertThrows(IllegalArgumentException.class, () -> new ActivityTuple("Yoga", NOV_10, "stretch"));
    }

    // mock presenter
    private static class FailingPresenter implements WorkoutHistoryOutputBoundary {
        @Override
        public void displayHistory(WorkoutHistoryOutputData outputData) {
            fail("Unexpected call to displayHistory");
        }

        @Override
        public void displayActivityToModify(WorkoutHistoryOutputData outputData) {
            fail("Unexpected call to displayActivityToModify");
        }

        @Override
        public void displayError(String errorMessage) {
            fail("Unexpected call to displayError: " + errorMessage);
        }
    }
}