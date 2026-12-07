package app;

import entity.Resume;
import interface_adapter.UiTasks;
import java.awt.Dialog;
import java.awt.Dimension;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import use_case.profile.ProfileRepository;
import use_case.resume.view_resume.ViewResumeDataAccessInterface;
import view.TailorResumeView;

/** Opens the AI resume tailoring window for a shortlisted internship. */
public final class TailorResumeDialogLauncher
    implements BiConsumer<String, String> {

  private final JTabbedPane tabs;
  private final ProfileRepository profiles;
  private final ViewResumeDataAccessInterface resumes;
  private final TailorResumeApplication application;
  private final UiTasks tasks;

  /**
   * Constructs the tailoring window launcher.
   *
   * @param tabs the application's tabbed pane
   * @param profiles the current profile repository
   * @param resumes the saved resume repository
   * @param application the assembled AI tailoring feature
   * @param worker background executor for loading saved resumes
   * @param ui Swing UI executor
   */
  public TailorResumeDialogLauncher(
      JTabbedPane tabs,
      ProfileRepository profiles,
      ViewResumeDataAccessInterface resumes,
      TailorResumeApplication application,
      Executor worker,
      Executor ui) {

    this.tabs = Objects.requireNonNull(tabs);
    this.profiles = Objects.requireNonNull(profiles);
    this.resumes = Objects.requireNonNull(resumes);
    this.application = Objects.requireNonNull(application);
    this.tasks = new UiTasks(
        Objects.requireNonNull(worker),
        Objects.requireNonNull(ui));
  }

  @Override
  public void accept(String postingId, String postingTitle) {
    tasks.read(
        this::loadResumeChoices,
        choices -> openWindow(postingId, postingTitle, choices),
        () -> JOptionPane.showMessageDialog(
            tabs,
            "Could not load your saved resumes. Check your profile.",
            "Resume Tailoring",
            JOptionPane.ERROR_MESSAGE));
  }

  private List<TailorResumeView.ResumeChoice> loadResumeChoices()
      throws Exception {

    String userId = profiles.load()
        .orElseThrow(() -> new IllegalStateException(
            "No saved profile."))
        .getOwner()
        .getUserId();

    List<Resume> saved = resumes.findAllByOwner(userId);

    return saved.stream()
        .map(resume -> new TailorResumeView.ResumeChoice(
            resume.getId(), resume.getName()))
        .collect(java.util.stream.Collectors.toList());
  }

  private void openWindow(
      String postingId,
      String postingTitle,
      List<TailorResumeView.ResumeChoice> choices) {

    if (choices.isEmpty()) {
      JOptionPane.showMessageDialog(
          tabs,
          "You don't have any saved resumes. "
              + "Upload one in the Resumes tab first.",
          "No Saved Resumes",
          JOptionPane.INFORMATION_MESSAGE);
      return;
    }

    int consent = JOptionPane.showConfirmDialog(
        tabs,
        "AI resume tailoring sends extracted text from your "
            + "selected resume and the internship description "
            + "to OpenAI for analysis.\n"
            + "Your original PDF will not be modified.\n\n"
            + "Do you agree to send this information when "
            + "you click Analyze Resume?",
        "AI Resume Tailoring - Privacy",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE);

    if (consent != JOptionPane.YES_OPTION) {
      return;
    }

    JDialog dialog = new JDialog(
        SwingUtilities.getWindowAncestor(tabs),
        "AI Resume Tailoring",
        Dialog.ModalityType.MODELESS);

    dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

    dialog.setContentPane(
        application.createView(postingId, postingTitle, choices));

    dialog.setSize(850, 650);
    dialog.setMinimumSize(new Dimension(650, 450));
    dialog.setLocationRelativeTo(tabs);
    dialog.setVisible(true);
  }
}