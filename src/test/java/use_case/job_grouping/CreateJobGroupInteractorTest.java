package use_case.job_grouping;

import entity.Job;
import entity.JobGroup;
import entity.Student;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CreateJobGroupInteractorTest {

    @Test
    public void successTest() {
        ArrayList<Job> jobs = new ArrayList<>();
        jobs.add(job("Software Developer"));

        ArrayList<Integer> jobIds = new ArrayList<>();
        jobIds.add(jobs.get(0).getId());

        CreateJobGroupInputData inputData =
                new CreateJobGroupInputData("Paul", "Summer Internships", jobIds);

        ArrayList<String> courses = new ArrayList<>();
        courses.add("CSC207");

        ArrayList<String> skills = new ArrayList<>();
        skills.add("Java");

        Student student = new Student("Paul", "password", courses, skills);

        StudentRepo repo = new StudentRepo(student);
        RecordingPresenter presenter = new RecordingPresenter();

        CreateJobGroupInteractor interactor =
                new CreateJobGroupInteractor(repo, s -> jobs, presenter);

        interactor.viewJobGroups("Paul");
        interactor.execute(inputData);

        assertNull(presenter.error);
        assertNotNull(presenter.output);
        assertEquals("Summer Internships", presenter.output.getGroupName());
        assertEquals(1, repo.saves);
        assertEquals(1, student.getJobGroups().size());

        JobGroup group = student.getJobGroups().get(0);

        assertEquals("Summer Internships", group.getName());
        assertEquals(1, group.getJobs().size());
        assertEquals("Software Developer", group.getJobs().get(0).getTitle());

        JobGroupOutputData groupData = presenter.output.getJobGroups().get(0);

        assertEquals("Summer Internships", groupData.getName());
        assertEquals(1, groupData.getJobs().size());
        assertEquals("Software Developer", groupData.getJobs().get(0).getTitle());
    }

    @Test
    public void failureEmptyNameTest() {
        CreateJobGroupInputData inputData =
                new CreateJobGroupInputData("Paul", "", new ArrayList<>());

        CreateJobGroupDataAccessInterface userRepository =
                new CreateJobGroupDataAccessInterface() {

                    @Override
                    public Student get(String username) {
                        return null;
                    }

                    @Override
                    public void save(Student student) {
                        fail("Student should not be saved.");
                    }
                };

        CreateJobGroupOutputBoundary failurePresenter =
                new CreateJobGroupOutputBoundary() {

                    @Override
                    public void prepareSuccessView(CreateJobGroupOutputData outputData) {
                        fail("Use case success is unexpected.");
                    }

                    @Override
                    public void prepareFailView(String errorMessage) {
                        assertEquals("Group name cannot be empty", errorMessage);
                    }
                };

        CreateJobGroupInputBoundary interactor =
                new CreateJobGroupInteractor(
                        userRepository, s -> new ArrayList<>(), failurePresenter);

        interactor.execute(inputData);
    }

    private static Job job(String title) {
        return new Job(
                title,
                new ArrayList<>(),
                "Google",
                "2026-11-20",
                "Internship",
                "Toronto",
                "$30/hour",
                "https://example.com/" + title);
    }

    /** Student DAO holding one student, counting how often it is saved. */
    private static class StudentRepo implements CreateJobGroupDataAccessInterface {
        final Student student;
        int saves;

        StudentRepo(Student student) {
            this.student = student;
        }

        @Override
        public Student get(String username) {
            return student.getName().equals(username) ? student : null;
        }

        @Override
        public void save(Student updatedStudent) {
            assertSame(student, updatedStudent);
            saves++;
        }
    }

    /** Presenter that records what it was asked to show. */
    private static class RecordingPresenter implements CreateJobGroupOutputBoundary {
        CreateJobGroupOutputData output;
        String error;

        @Override
        public void prepareSuccessView(CreateJobGroupOutputData outputData) {
            output = outputData;
            error = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
            output = null;
        }
    }

    @Test
    public void existingGroupNameAddsToThatGroupTest() {
        StudentRepo repo = new StudentRepo(new Student("Paul", "password"));
        RecordingPresenter presenter = new RecordingPresenter();

        Job jobA = job("A");
        Job jobB = job("B");

        ArrayList<Job> jobs = new ArrayList<>();
        jobs.add(jobA);
        jobs.add(jobB);

        CreateJobGroupInteractor interactor =
                new CreateJobGroupInteractor(repo, s -> jobs, presenter);

        interactor.viewJobGroups("Paul");

        ArrayList<Integer> first = new ArrayList<>();
        first.add(jobA.getId());

        interactor.execute(
                new CreateJobGroupInputData("Paul", "Summer", first));

        ArrayList<Integer> second = new ArrayList<>();
        second.add(jobA.getId());
        second.add(jobB.getId());

        interactor.execute(
                new CreateJobGroupInputData("Paul", " summer ", second));

        assertNull(presenter.error);
        assertEquals(2, repo.saves);
        assertEquals(1, repo.student.getJobGroups().size());

        JobGroup group = repo.student.getJobGroups().get(0);

        assertEquals("Summer", group.getName());
        assertEquals(2, group.getJobs().size(),
                "Job A should not be added twice.");

        assertNull(presenter.output.getAvailableJobs(),
                "Saving should not reload the jobs.");
    }

    @Test
    public void viewJobGroupsIncludesAvailableJobsTest() {
        Student student = new Student("Paul", "password");

        ArrayList<Job> jobs = new ArrayList<>();
        jobs.add(job("A"));
        jobs.add(job("B"));

        RecordingPresenter presenter = new RecordingPresenter();

        CreateJobGroupInteractor interactor =
                new CreateJobGroupInteractor(
                        new StudentRepo(student), s -> jobs, presenter);

        interactor.viewJobGroups("Paul");

        assertNull(presenter.error);
        assertNull(presenter.output.getGroupName());

        ArrayList<JobOutputData> availableJobs =
                presenter.output.getAvailableJobs();

        assertEquals(jobs.size(), availableJobs.size());

        for (int i = 0; i < jobs.size(); i++) {
            assertEquals(jobs.get(i).getId(), availableJobs.get(i).getId());
            assertEquals(jobs.get(i).getTitle(), availableJobs.get(i).getTitle());
            assertEquals(jobs.get(i).getCompany(), availableJobs.get(i).getCompany());
            assertEquals(jobs.get(i).getLocations(), availableJobs.get(i).getLocations());
        }

        assertNull(presenter.output.getJobsError());
    }

    @Test
    public void viewJobGroupsStillShowsGroupsWhenJobsFailTest() {
        Student student = new Student("Paul", "password");

        ArrayList<Job> saved = new ArrayList<>();
        saved.add(job("A"));

        student.addJobGroup(new JobGroup("Saved", saved));

        RecordingPresenter presenter = new RecordingPresenter();

        CreateJobGroupInteractor interactor =
                new CreateJobGroupInteractor(
                        new StudentRepo(student),
                        s -> {
                            throw new RuntimeException(
                                    "Could not reach the job search service.");
                        },
                        presenter);

        interactor.viewJobGroups("Paul");

        assertNull(presenter.error);
        assertEquals(1, presenter.output.getJobGroups().size());
        assertEquals("Saved",
                presenter.output.getJobGroups().get(0).getName());

        assertTrue(presenter.output.getAvailableJobs().isEmpty());

        assertEquals(
                "Could not reach the job search service.",
                presenter.output.getJobsError());
    }

    @Test
    public void invalidJobIdTest() {
        StudentRepo repo = new StudentRepo(new Student("Paul", "password"));
        RecordingPresenter presenter = new RecordingPresenter();

        Job availableJob = job("A");
        Job unavailableJob = job("B");

        ArrayList<Job> jobs = new ArrayList<>();
        jobs.add(availableJob);

        CreateJobGroupInteractor interactor =
                new CreateJobGroupInteractor(repo, s -> jobs, presenter);

        interactor.viewJobGroups("Paul");

        ArrayList<Integer> jobIds =
                new ArrayList<>(List.of(
                        availableJob.getId(), unavailableJob.getId()));

        interactor.execute(
                new CreateJobGroupInputData("Paul", "Summer", jobIds));

        assertEquals("Selected job not found", presenter.error);
        assertEquals(0, repo.saves);
        assertTrue(repo.student.getJobGroups().isEmpty());
    }

    @Test
    public void jobsNotLoadedTest() {
        StudentRepo repo = new StudentRepo(new Student("Paul", "password"));
        RecordingPresenter presenter = new RecordingPresenter();

        Job availableJob = job("A");

        ArrayList<Job> jobs = new ArrayList<>();
        jobs.add(availableJob);

        CreateJobGroupInteractor interactor =
                new CreateJobGroupInteractor(repo, s -> jobs, presenter);

        ArrayList<Integer> jobIds = new ArrayList<>();
        jobIds.add(availableJob.getId());

        interactor.execute(
                new CreateJobGroupInputData("Paul", "Summer", jobIds));

        assertEquals("Please reload your available jobs", presenter.error);
        assertEquals(0, repo.saves);
        assertTrue(repo.student.getJobGroups().isEmpty());
    }
}