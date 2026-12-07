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
  private static final String LOGGED_OUT_MESSAGE = "Log in to a profile to use Resumes.";

  private final JPanel views = new JPanel();
  private final CardLayout cardLayout = new CardLayout();
  private final ViewManagerModel viewManagerModel = new ViewManagerModel();
  private ResumeFeatureFactory resumeFeatureFactory;

  /** Constructs the builder and prepares the shared CardLayout panel. */
  public ResumeApplication() {
    views.setLayout(cardLayout);
    views.setPreferredSize(new Dimension(1000, 700));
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

    resumeFeatureFactory =
        new ResumeFeatureFactory(viewManagerModel, resumeDataAccessObject, owner);

    views.add(resumeFeatureFactory.getSavedResumeView(), ResumeFeatureFactory.SAVED_VIEW);
    views.add(resumeFeatureFactory.getResumeBuilderView(), ResumeFeatureFactory.BUILDER_VIEW);
    views.add(resumeFeatureFactory.getCompletedResumeView(), ResumeFeatureFactory.COMPLETED_VIEW);

    new ViewManager(views, cardLayout, viewManagerModel);

    // Showing the saved list also loads it (see ResumeFeatureFactory).
    viewManagerModel.setState(ResumeFeatureFactory.SAVED_VIEW);
    viewManagerModel.firePropertyChanged();

    return views;
  }

  /**
   * Reloads the saved resumes list from storage, picking up changes made by another window.
   * Whatever screen the student is on stays showing.
   */
  public void refreshSavedResumes() {
    if (resumeFeatureFactory != null) {
      resumeFeatureFactory.getViewResumeController().execute();
    }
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
   * screens, with no restart needed. Each time the student comes back to the tab, the saved
   * list is read again so resumes saved in another window appear.
   *
   * <p>If the saved resumes file cannot be read, the saved list shows the error and the rest of
   * the app keeps working. The file is read again the next time the student opens the tab.
   *
   * @param tabs the tab pane Main.java already built via ProfileApplication
   * @param profiles repository used to detect whether a profile is saved yet
   * @param resumesPath file the resumes feature should persist resumes to
   */
  public static void addResumesTab(
      JTabbedPane tabs, ProfileRepository profiles, Path resumesPath) {
    ResumesTab tab = new ResumesTab(tabs, profiles, resumesPath);
    tab.update();
    tabs.addChangeListener(event -> tab.update());
  }

  /** Keeps the Resumes tab in step with the saved profile and the resumes file. */
  private static final class ResumesTab {
    private final JTabbedPane tabs;
    private final ProfileRepository profiles;
    private final FileResumeDataAccess resumeDataAccessObject;
    private final JLabel message = new JLabel(LOGGED_OUT_MESSAGE, SwingConstants.CENTER);
    private final JPanel placeholder = new JPanel(new BorderLayout());
    private final int index;
    private ResumeApplication application;
    private boolean wasSelected;

    ResumesTab(JTabbedPane tabs, ProfileRepository profiles, Path resumesPath) {
      this.tabs = tabs;
      this.profiles = profiles;
      this.resumeDataAccessObject = new FileResumeDataAccess(resumesPath);
      placeholder.add(message, BorderLayout.CENTER);
      tabs.addTab(RESUMES_TAB, placeholder);
      this.index = tabs.indexOfTab(RESUMES_TAB);
    }

    void update() {
      boolean selected = tabs.getSelectedIndex() == index;
      boolean returning = selected && !wasSelected;
      wasSelected = selected;

      if (application != null) {
        if (returning) {
          application.refreshSavedResumes();
        }
        return;
      }

      Optional<QualificationProfile> profile;
      try {
        profile = profiles.load();
      } catch (ProfileStorageException exception) {
        return;
      }
      if (profile.isEmpty()) {
        message.setText(LOGGED_OUT_MESSAGE);
        return;
      }

      // Building the panel never throws for an unreadable resumes file: the saved list shows
      // that error itself, and is read again whenever the student comes back to the tab.
      application = new ResumeApplication();
      tabs.setComponentAt(
          index, application.buildPanel(resumeDataAccessObject, profile.get().getOwner()));
    }
  }
}
