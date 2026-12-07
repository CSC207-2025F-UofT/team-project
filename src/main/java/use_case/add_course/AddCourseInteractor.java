package use_case.add_course;

import entity.Student;
import entity.StudentFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import entity.Student;
import entity.StudentFactory;
import use_case.undo.CommandHistory;

/** The Interactor for the Add Course Use Case. */
public class AddCourseInteractor implements AddCourseInputBoundary {

  private static final Pattern COURSE_CODE = Pattern.compile("^[A-Z]{3}\\d{3}([HY]\\d)?$");

  private final FileCourseDataAccessInterface fileDataAccessObject;
  private final MemoryCourseDataAccessInterface memoryDataAccessObject;
  private final AddCourseOutputBoundary addCoursePresenter;
  private final CommandHistory commandHistory;
  private final StudentFactory studentFactory;

  /** Creates an interactor with the given data access objects and presenter. */
  public AddCourseInteractor(
          FileCourseDataAccessInterface fileDataAccessObject,
          MemoryCourseDataAccessInterface memoryDataAccessObject,
          AddCourseOutputBoundary addCoursePresenter,
          StudentFactory studentFactory,
          CommandHistory commandHistory) {
    this.fileDataAccessObject = fileDataAccessObject;
    this.memoryDataAccessObject = memoryDataAccessObject;
    this.addCoursePresenter = addCoursePresenter;
    this.studentFactory = studentFactory;
    this.commandHistory = commandHistory;
  }
  @Override
  public void execute(AddCourseInputData addCourseInputData) {
    final String username = fileDataAccessObject.getCurrentUsername();
    final Student student = fileDataAccessObject.get(username);
    if (student == null) {
      addCoursePresenter.prepareFailView("Please log in first.");
      return;
    }
    final ArrayList<String> currentCourses = student.getCourses();

    final List<String> addedCourses = new ArrayList<>();
    final List<String> rejectedCourses = new ArrayList<>();

    for (String rawCode : addCourseInputData.getRawCourseCodes()) {
      if (rawCode == null) {
        rawCode = "";
      }
      final String code = rawCode.replaceAll("\\s+", "").toUpperCase();
      if (code.isEmpty()) {
        continue;
      }
      Pattern COURSE_CODE = Pattern.compile("^[A-Z]{3}\\d{3}([HY]\\d)?$");
      boolean validity = COURSE_CODE.matcher(code).matches();

      if (!validity) {
        rejectedCourses.add(code + " (invalid format)");
        continue;
      }

      final String fullCode = memoryDataAccessObject.findFullCode(code);
      if (fullCode == null) {
        rejectedCourses.add(code + " (not found)");
      } else if (currentCourses.contains(fullCode) || addedCourses.contains(fullCode)) {
        rejectedCourses.add(fullCode + " (already added)");
      } else {
        addedCourses.add(fullCode);
      }
    }

    if (addedCourses.isEmpty()) {
      if (rejectedCourses.isEmpty()) {
        addCoursePresenter.prepareSuccessView(
                new AddCourseOutputData(addedCourses, rejectedCourses, student.getCourses()));
      } else {
        addCoursePresenter.prepareFailView(
            "No courses were added: " + String.join(", ", rejectedCourses));
      }
      return;
    }

    final ArrayList<String> allCourses = new ArrayList<>(currentCourses);
    allCourses.addAll(addedCourses);

    final Student updatedStudent =
        studentFactory.create(
            student.getName(),
            student.getPassword(),
            allCourses,
            student.getSkills(),
            student.getJobGroups());
    commandHistory.run(new AddCourseCommand(fileDataAccessObject, student, updatedStudent));

    addCoursePresenter.prepareSuccessView(
        new AddCourseOutputData(addedCourses, rejectedCourses, allCourses));
  }

  @Override
  public void switchToAddCourseView() {
    addCoursePresenter.switchToAddCourseView();
  }

  @Override
  public void switchToLoggedInView() {
    addCoursePresenter.switchToLoggedInView();
  }
}
