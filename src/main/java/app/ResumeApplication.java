package app;

import data_access.FileResumeDataAccess;
import data_access.InMemoryResumeDataAccessObject;
import entity.QualificationProfile;
import entity.User;
import interface_adapter.ViewManagerModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.nio.file.Path;
import java.util.Optional;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import use_case.profile.ProfileRepository;
import use_case.profile.ProfileStorageException;
import use_case.resume.create_resume.CreateResumeDataAccessInterface;
import use_case.resume.delete_resume.DeleteResumeDataAccessInterface;
import use_case.resume.import_resume.ImportResumeDataAccessInterface;
import use_case.resume.view_resume.ViewResumeDataAccessInterface;
import view.ViewManager;

/**
 * Composition root for the Resume feature: wires the three resume screens into one panel.
 */
public final class ResumeApplication {

  private static final String RESUMES_TAB = "Resumes";

  private final JPanel views = new JPanel();
  private final CardLayout cardLayout = new CardLayout();
  private final ViewManagerModel viewManagerModel = new ViewManagerModel();

  /** Constructs the builder and prepares the shared CardLayout panel. */
  public ResumeApplication() {
    views.setLayout(cardLayout);
    views.setPreferredSize(new Dimension(900, 650));
  }

  /**
   * Assembles the Resume feature against the given DAO and owner, returning the panel ready
   * to embed in another window.
   *
   * @param resumeDataAccessObject the DAO used to store and look up resumes
   * @param owner the profile's user every resume created here belongs to
   * @param <T> a DAO satisfying all four resume use cases' narrow DAO interfaces
   * @return the panel holding the three resume screens
   */
  public <T extends CreateResumeDataAccessInterface
      & ImportResumeDataAccessInterface
      & DeleteResumeDataAccessInterface
      & ViewResumeDataAccessInterface> JPanel buildPanel(T resumeDataAccessObject, User owner) {

    ResumeFeatureFactory resumeFeatureFactory =
        new ResumeFeatureFactory(viewManagerModel, resumeDataAccessObject, owner);

    views.add(resumeFeatureFactory.getSavedResumeView(), ResumeFeatureFactory.SAVED_VIEW);
    views.add(resumeFeatureFactory.getResumeBuilderView(), ResumeFeatureFactory.BUILDER_VIEW);
    views.add(resumeFeatureFactory.getCompletedResumeView(), ResumeFeatureFactory.COMPLETED_VIEW);

    new ViewManager(views, cardLayout, viewManagerModel);

    viewManagerModel.setState(ResumeFeatureFactory.SAVED_VIEW);
    viewManagerModel.firePropertyChanged();

    resumeFeatureFactory.getViewResumeController().execute();

    return views;
  }

  /**
   * Assembles a standalone window, for running the Resume feature by itself.
   *
   * @return a window ready to be shown
   */
  public JFrame build() {
    JPanel panel = buildPanel(new InMemoryResumeDataAccessObject(), new User());

    JFrame frame = new JFrame("Resume Manager");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setContentPane(panel);
    frame.pack();
    frame.setLocationRelativeTo(null);
    return frame;
  }

  /**
   * Launches the Resume Manager application standalone, for quick manual testing.
   *
   * @param args unused command-line arguments
   */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new ResumeApplication().build().setVisible(true));
  }

  /**
   * Adds a "Resumes" tab to {@code tabs}. The tab is always clickable: until a profile exists
   * it shows a "log in" message, and the moment one does (checked on startup and every time the
   * student switches tabs, like the Recommendations tab) it is swapped for the real Resume
   * screens, with no restart needed.
   *
   * @param tabs the tab pane Main.java already built via ProfileApplication
   * @param profiles repository used to detect whether a profile is saved yet
   * @param resumesPath file the resumes feature should persist resumes to
   */
  public static void addResumesTab(
      JTabbedPane tabs, ProfileRepository profiles, Path resumesPath) {
    FileResumeDataAccess resumeDataAccessObject = new FileResumeDataAccess(resumesPath);

    JPanel placeholder = unavailablePanel();
    tabs.addTab(RESUMES_TAB, placeholder);
    int resumesIndex = tabs.indexOfTab(RESUMES_TAB);

    checkLoggedIn(tabs, resumesIndex, placeholder, profiles, resumeDataAccessObject);
    tabs.addChangeListener(event ->
        checkLoggedIn(tabs, resumesIndex, placeholder, profiles, resumeDataAccessObject));
  }

  private static void checkLoggedIn(
      JTabbedPane tabs, int resumesIndex, JPanel placeholder, ProfileRepository profiles,
      FileResumeDataAccess resumeDataAccessObject) {
    if (tabs.getComponentAt(resumesIndex) != placeholder) {
      return;
    }
    Optional<QualificationProfile> profile;
    try {
      profile = profiles.load();
    } catch (ProfileStorageException exception) {
      return;
    }
    profile.ifPresent(qualificationProfile ->
        tabs.setComponentAt(
            resumesIndex,
            new ResumeApplication().buildPanel(
                resumeDataAccessObject, qualificationProfile.getOwner())));
  }

  private static JPanel unavailablePanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.add(
        new JLabel("Log in to a profile to use Resumes.", SwingConstants.CENTER),
        BorderLayout.CENTER);
    return panel;
  }
}