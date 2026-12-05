package view;

import interface_adapter.skills_list.SkillListController;
import interface_adapter.skills_list.SkillListState;
import interface_adapter.skills_list.SkillListViewModel;
import interface_adapter.skills_list.SkillListViewModelListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/** The View that shows the skills extracted from the student's courses. */
public class SkillsListView extends JPanel implements SkillListViewModelListener {

  private static final Color LINKEDIN_BLUE = new Color(10, 102, 194);
  private static final Color TEXT_COLOR = new Color(35, 40, 45);

  private final SkillListViewModel skillListViewModel;
  private final DefaultListModel<String> skillsListModel = new DefaultListModel<>();
  private final JList<String> skillsList = new JList<>(skillsListModel);
  private final JLabel errorLabel = new JLabel(" ");
  private SkillListController skillListController;

  /** Creates the view and binds it to the given view model. */
  public SkillsListView(SkillListViewModel skillListViewModel) {
    this.skillListViewModel = skillListViewModel;
    this.skillListViewModel.addListener(this);

    setLayout(new BorderLayout(0, 12));
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

    final JLabel pageTitle = new JLabel(SkillListViewModel.TITLE_LABEL);
    pageTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
    pageTitle.setForeground(TEXT_COLOR);
    add(pageTitle, BorderLayout.NORTH);

    add(createSkillsPanel(), BorderLayout.CENTER);

    final JButton backButton = new JButton("Back");
    backButton.addActionListener(evt -> {
      if (skillListController != null) {
        skillListController.switchToLoggedInView();
      }
    });
    final JPanel footer = new JPanel(new BorderLayout());
    footer.setBackground(Color.WHITE);
    footer.add(backButton, BorderLayout.WEST);
    add(footer, BorderLayout.SOUTH);
  }

  /** Builds the list panel exactly like the jobs panel in JobListView. */
  private JPanel createSkillsPanel() {
    final JPanel panel = new JPanel(new BorderLayout(0, 8));
    panel.setBackground(Color.WHITE);

    final JLabel listTitle = new JLabel("Your skills");
    listTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
    listTitle.setForeground(TEXT_COLOR);

    errorLabel.setForeground(new Color(180, 35, 35));
    errorLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));

    final JPanel heading = new JPanel(new BorderLayout());
    heading.setBackground(Color.WHITE);
    heading.add(listTitle, BorderLayout.NORTH);
    heading.add(errorLabel, BorderLayout.SOUTH);
    panel.add(heading, BorderLayout.NORTH);

    skillsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    skillsList.setBackground(Color.WHITE);
    skillsList.setCellRenderer(new SkillCellRenderer());

    final JScrollPane scrollPane = new JScrollPane(skillsList);
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));
    panel.add(scrollPane, BorderLayout.CENTER);
    return panel;
  }

  @Override
  public void stateChanged() {
    final SkillListState state = skillListViewModel.getState();
    errorLabel.setText(state.getSkillsError() == null ? " " : state.getSkillsError());
    skillsListModel.clear();
    if (state.getSkillsError() == null) {
      for (String skill : state.getSkills()) {
        skillsListModel.addElement(skill);
      }
    }
  }

  public void setSkillListController(SkillListController skillListController) {
    this.skillListController = skillListController;
  }

  /** Same card style as JobListCellRenderer, with the skill name as the title. */
  private static class SkillCellRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(
            JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
      final JPanel card = new JPanel(new BorderLayout());
      card.setOpaque(true);
      card.setBackground(isSelected ? new Color(232, 242, 250) : Color.WHITE);
      card.setBorder(
              BorderFactory.createCompoundBorder(
                      BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 229, 233)),
                      BorderFactory.createEmptyBorder(12, 14, 12, 14)));

      final JLabel title = new JLabel(String.valueOf(value));
      title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
      title.setForeground(LINKEDIN_BLUE);
      card.add(title, BorderLayout.CENTER);
      return card;
    }
  }
}
