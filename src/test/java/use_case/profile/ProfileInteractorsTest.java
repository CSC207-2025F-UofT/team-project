package use_case.profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.QualificationProfile;
import entity.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import use_case.create_profile.CreateProfileInteractor;
import use_case.update_profile.UpdateProfileInteractor;
import use_case.update_profile.UpdateProfileOutputBoundary;

/** Tests the create and update use cases directly through their storage and output boundaries. */
class ProfileInteractorsTest {
  private final MemoryProfiles profiles = new MemoryProfiles();
  private final RecordingOutput output = new RecordingOutput();
  private final CreateProfileInteractor create = new CreateProfileInteractor(profiles, output);
  private final UpdateProfileInteractor update = new UpdateProfileInteractor(profiles, output);

  @Test
  void createSavesNormalizedFieldsAndPresentsTheCommittedSnapshot() {
    create.execute(new ProfileData(" Math ", "2028", "Java, java, SQL", "", "", "ANY"));

    QualificationProfile profile = profiles.current.getProfile();
    assertEquals("Math", profile.getProgram());
    assertEquals(List.of("Java", "SQL"), profile.getSkills());
    assertFalse(profile.getOwner().getUserId().isBlank());
    assertSame(profiles.current, output.saved);
    assertNull(output.error);
  }

  @Test
  void createRejectsAnUnrecognizedArrangementWithoutSaving() {
    create.execute(new ProfileData("Math", "", "Java", "", "", "sometimes"));

    assertEquals("Choose Any, Remote, Hybrid or On-site.", output.error);
    assertNull(profiles.current);
    assertNull(output.saved);
  }

  @Test
  void updatePreservesOwnerAndPassesTheLoadedSnapshotToStorage() {
    SavedProfile original = existingProfile();
    profiles.current = original;

    update.execute(new ProfileData("CS", "", "SQL", "", "", "ANY"), original);

    assertSame(original, profiles.updateBaseline);
    assertSame(original.getProfile().getOwner(), profiles.current.getProfile().getOwner());
    assertEquals("CS", profiles.current.getProfile().getProgram());
    assertEquals(List.of("SQL"), profiles.current.getProfile().getSkills());
    assertSame(profiles.current, output.saved);
    assertNull(output.error);
  }

  @Test
  void updateReportsStorageFailureAndLeavesTheOriginalProfileIntact() {
    SavedProfile original = existingProfile();
    profiles.current = original;
    profiles.writeFailure = new ProfileStorageException("Could not save the profile.");

    update.execute(new ProfileData("CS", "", "SQL", "", "", "ANY"), original);

    assertSame(original, profiles.current);
    assertEquals("Could not save the profile.", output.error);
    assertNull(output.saved);
  }

  @Test
  void loadPresentsTheStoredSnapshot() {
    profiles.current = existingProfile();

    update.loadProfile();

    assertSame(profiles.current, output.loaded);
    assertFalse(output.missing);
  }

  @Test
  void loadReportsMissingProfileWhenStorageIsEmpty() {
    update.loadProfile();

    assertTrue(output.missing);
    assertNull(output.loaded);
  }

  @Test
  void loadReportsReadFailureWithoutOfferingToCreateAnotherProfile() {
    profiles.readFailure = new ProfileStorageException("Could not read the profile.");

    update.loadProfile();

    assertEquals("Could not read the profile.", output.loadError);
    assertFalse(output.missing);
    assertNull(output.loaded);
  }

  private static SavedProfile existingProfile() {
    User owner = new User("student-1", "Alex", "");
    ProfileData original = new ProfileData("Math", "", "Java", "", "", "ANY");
    return new SavedProfile(original.toProfile(owner), UUID.randomUUID());
  }

  private static final class MemoryProfiles implements ProfileRepository {
    private SavedProfile current;
    private SavedProfile updateBaseline;
    private ProfileStorageException writeFailure;
    private ProfileStorageException readFailure;

    @Override
    public Optional<SavedProfile> loadSnapshot() throws ProfileStorageException {
      if (readFailure != null) {
        throw readFailure;
      }
      return Optional.ofNullable(current);
    }

    @Override
    public SavedProfile create(QualificationProfile profile) {
      current = new SavedProfile(profile, UUID.randomUUID());
      return current;
    }

    @Override
    public SavedProfile update(QualificationProfile profile, SavedProfile baseline)
        throws ProfileStorageException {
      updateBaseline = baseline;
      if (writeFailure != null) {
        throw writeFailure;
      }
      current = new SavedProfile(profile, UUID.randomUUID());
      return current;
    }
  }

  private static final class RecordingOutput implements UpdateProfileOutputBoundary {
    private SavedProfile saved;
    private SavedProfile loaded;
    private String error;
    private String loadError;
    private boolean missing;

    @Override
    public void presentSaved(SavedProfile snapshot) {
      saved = snapshot;
    }

    @Override
    public void presentError(String message) {
      error = message;
    }

    @Override
    public void presentLoaded(SavedProfile snapshot) {
      loaded = snapshot;
    }

    @Override
    public void presentMissing() {
      missing = true;
    }

    @Override
    public void presentLoadError(String message) {
      loadError = message;
    }
  }
}
