package interface_adapter.resume;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import interface_adapter.resume.create_resume.CreateResumeController;
import interface_adapter.resume.delete_resume.DeleteResumeController;
import interface_adapter.resume.import_resume.ImportResumeController;
import interface_adapter.resume.view_resume.ViewResumeController;
import org.junit.jupiter.api.Test;
import use_case.resume.create_resume.CreateResumeInputData;
import use_case.resume.delete_resume.DeleteResumeInputData;
import use_case.resume.import_resume.ImportResumeInputData;

class ResumeControllersTest {
  @Test
  void createControllerBuildsInputData() {
    CreateResumeInputData[] captured = new CreateResumeInputData[1];

    new CreateResumeController(data -> captured[0] = data)
        .createResume("Name", new byte[] {1});

    assertEquals("Name", captured[0].getName());
    assertArrayEquals(new byte[] {1}, captured[0].getPdf());
  }

  @Test
  void importControllerBuildsInputData() {
    ImportResumeInputData[] captured = new ImportResumeInputData[1];

    new ImportResumeController(data -> captured[0] = data)
        .importResume("Name", new byte[] {1});

    assertEquals("Name", captured[0].getName());
    assertArrayEquals(new byte[] {1}, captured[0].getPdf());
  }

  @Test
  void deleteControllerBuildsInputData() {
    DeleteResumeInputData[] captured = new DeleteResumeInputData[1];

    new DeleteResumeController(data -> captured[0] = data).deleteResume("r1");

    assertEquals("r1", captured[0].getId());
  }

  @Test
  void viewControllerCallsExecute() {
    boolean[] called = {false};

    new ViewResumeController(() -> called[0] = true).execute();

    assertTrue(called[0]);
  }
}