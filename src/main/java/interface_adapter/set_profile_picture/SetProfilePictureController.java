package interface_adapter.set_profile_picture;

import use_case.set_profile_picture.SetProfilePictureInputBoundary;
import use_case.set_profile_picture.SetProfilePictureInputData;

/** Passes the picture the user chose to the Set Profile Picture use case. */
public class SetProfilePictureController {
  private final SetProfilePictureInputBoundary interactor;

  /** Creates a controller that forwards profile picture changes to the given use case. */
  public SetProfilePictureController(SetProfilePictureInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Asks the Set Profile Picture use case to use the picture at the given path. */
  public void execute(String profilePicturePath) {
    interactor.execute(new SetProfilePictureInputData(profilePicturePath));
  }
}