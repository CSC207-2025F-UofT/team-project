package view.browse_food;

import entity.Building;
import entity.FoodType;
import entity.Subject;
import interface_adapter.browse_food.BrowseFoodController;
import interface_adapter.browse_food.BrowseFoodViewModel;
import interface_adapter.browse_food.FoodEventDisplayData;
import interface_adapter.view_reports.ViewReportsController;
import interface_adapter.view_reports.ViewReportsViewModel;
import view.report_food.ReportFoodEventView;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;


/**
 * View for discovering free food events.
 */
public class BrowseFoodView extends JPanel
    implements PropertyChangeListener {

  private static final Color BACKGROUND = new Color(245, 248, 253);
  private static final Color NAVY = new Color(22, 40, 78);
  private static final Color MUTED = new Color(99, 113, 135);
  private static final Color BLUE = new Color(45, 120, 235);

  private final BrowseFoodViewModel viewModel;
  private final BrowseFoodController controller;
  private final List<Building> buildings;

  private final ReportFoodEventView reportView;
  private final ViewReportsController viewReportsController;
  private final ViewReportsViewModel viewReportsViewModel;

  private final DefaultListModel<FoodEventDisplayData> eventListModel =
      new DefaultListModel<>();

  private final JList<FoodEventDisplayData> eventList =
      new JList<>(eventListModel);

  private final JPanel detailsContent = new JPanel();

  private final JTextField searchField = new JTextField();

  private final JComboBox<String> foodTypeBox = new JComboBox<>();
  private final JComboBox<String> buildingBox = new JComboBox<>();
  private final JComboBox<String> subjectBox = new JComboBox<>();

  private final JComboBox<String> distanceBox = new JComboBox<>(
      new String[]{
          "Any Distance",
          "Within 250 m",
          "Within 500 m",
          "Within 1 km",
          "Within 2 km"
      });

  private final JCheckBox noRegistrationBox =
      new JCheckBox("No registration required");

  private final JButton searchButton = new JButton("Search");

  private Building startingBuilding;

  /**
   * Constructs the browse food view.
   *
   * @param viewModel  the view model containing search results
   * @param controller the controller for executing searches
   * @param buildings  the available campus buildings
   */
  public BrowseFoodView(
      BrowseFoodViewModel viewModel,
      BrowseFoodController controller,
      List<Building> buildings,
      ReportFoodEventView reportView,
      ViewReportsController viewReportsController,
      ViewReportsViewModel viewReportsViewModel) {

    this.viewModel = viewModel;
    this.controller = controller;
    this.buildings = List.copyOf(buildings);
    this.reportView = reportView;

    this.viewReportsController = viewReportsController;
    this.viewReportsViewModel = viewReportsViewModel;

    setLayout(new BorderLayout(0, 20));
    setBackground(BACKGROUND);
    setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

    initializeFilterOptions();

    add(createFilterPanel(), BorderLayout.NORTH);
    add(createResultsPanel(), BorderLayout.CENTER);

    eventList.addListSelectionListener(event -> {
      if (!event.getValueIsAdjusting()) {
        showEventDetails(eventList.getSelectedValue());
      }
    });

    viewModel.addPropertyChangeListener(this);
    refreshEvents();
  }

  /**
   * Initializes filter options using the available domain data.
   */
  private void initializeFilterOptions() {
    foodTypeBox.addItem("All Food Types");

    for (FoodType foodType : FoodType.values()) {
      foodTypeBox.addItem(foodType.name());
    }

    subjectBox.addItem("All Subjects");

    for (Subject subject : Subject.values()) {
      subjectBox.addItem(subject.name());
    }

    buildingBox.addItem("All Buildings");

    buildings.stream()
        .map(Building::getBuildingName)
        .distinct()
        .sorted()
        .forEach(buildingBox::addItem);
  }

  /**
   * Creates the search and filter area.
   *
   * @return the filter panel
   */
  private JPanel createFilterPanel() {
    JPanel filterPanel = new JPanel(new BorderLayout(0, 20));
    filterPanel.setOpaque(false);

    JLabel title = new JLabel("Discover FREE FOOD!");
    title.setFont(new Font("SansSerif", Font.BOLD, 27));
    title.setForeground(NAVY);
    title.setHorizontalAlignment(JLabel.CENTER);
    filterPanel.add(title, BorderLayout.NORTH);

    JPanel controlsPanel = new JPanel(new GridLayout(3, 1, 0, 14));
    controlsPanel.setOpaque(false);

    // Row 1: Keyword search and sorting.
    JPanel searchRow = new JPanel(new BorderLayout(15, 0));
    searchRow.setOpaque(false);

    searchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
    searchField.setToolTipText("Search food events...");
    searchField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 228, 240)),
        BorderFactory.createEmptyBorder(10, 12, 10, 12)));

//    JComboBox<String> sortBox = new JComboBox<>(new String[] {
//        "Sort By (Coming Soon)",
//        "Newest First",
//        "Nearest First",
//        "Location (A-Z)"
//    });
//
//    sortBox.setPreferredSize(new Dimension(180, 40));
//    sortBox.setEnabled(false);

    searchRow.add(searchField, BorderLayout.CENTER);
//    searchRow.add(sortBox, BorderLayout.EAST);

    // Row 2: Main filters.
    JPanel optionsRow = new JPanel(new GridLayout(1, 4, 14, 0));
    optionsRow.setOpaque(false);

    optionsRow.add(foodTypeBox);
    optionsRow.add(buildingBox);
    optionsRow.add(subjectBox);
    optionsRow.add(distanceBox);

    // Row 3: Registration filter and search button.
    JPanel actionRow = new JPanel(new BorderLayout(15, 0));
    actionRow.setOpaque(false);

    noRegistrationBox.setOpaque(false);
    noRegistrationBox.setForeground(NAVY);
    noRegistrationBox.setFont(new Font("SansSerif", Font.PLAIN, 13));

    searchButton.setBackground(BLUE);
    searchButton.setForeground(Color.WHITE);
    searchButton.setFont(new Font("SansSerif", Font.BOLD, 14));
    searchButton.setFocusPainted(false);
    searchButton.setBorderPainted(false);
    searchButton.setOpaque(true);
    searchButton.setPreferredSize(new Dimension(180, 40));

    searchButton.addActionListener(event -> executeSearch());
    searchField.addActionListener(event -> executeSearch());

    actionRow.add(noRegistrationBox, BorderLayout.WEST);
    actionRow.add(searchButton, BorderLayout.EAST);

    controlsPanel.add(searchRow);
    controlsPanel.add(optionsRow);
    controlsPanel.add(actionRow);

    filterPanel.add(controlsPanel, BorderLayout.CENTER);

    return filterPanel;
  }

  /**
   * Creates the event list and details panels.
   *
   * @return the results panel
   */
  private JPanel createResultsPanel() {
    JPanel resultsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
    resultsPanel.setOpaque(false);

    JPanel listPanel = new JPanel(new BorderLayout());
    listPanel.setBackground(Color.WHITE);
    listPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(215, 222, 232)),
        BorderFactory.createEmptyBorder(0, 0, 10, 0)));

    listPanel.add(
        createSectionTitle("  Available Food"), BorderLayout.NORTH);

    eventList.setBackground(Color.WHITE);
    eventList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    eventList.setCellRenderer(new FoodEventCardRenderer());
    eventList.setFixedCellHeight(125);

    JScrollPane listScroll = new JScrollPane(eventList);
    listScroll.setBorder(BorderFactory.createEmptyBorder());
    listPanel.add(listScroll, BorderLayout.CENTER);

    JPanel detailsPanel = new JPanel(new BorderLayout());
    detailsPanel.setBackground(Color.WHITE);
    detailsPanel.setBorder(
        BorderFactory.createLineBorder(new Color(215, 222, 232)));

    detailsPanel.add(
        createSectionTitle("  Event Details"), BorderLayout.NORTH);

    detailsContent.setLayout(
        new BoxLayout(detailsContent, BoxLayout.Y_AXIS));
    detailsContent.setBackground(Color.WHITE);
    detailsContent.setBorder(
        BorderFactory.createEmptyBorder(18, 18, 18, 18));

    JScrollPane detailsScroll = new JScrollPane(detailsContent);
    detailsScroll.setBorder(BorderFactory.createEmptyBorder());
    detailsPanel.add(detailsScroll, BorderLayout.CENTER);

    resultsPanel.add(listPanel);
    resultsPanel.add(detailsPanel);

    return resultsPanel;
  }

  private JLabel createSectionTitle(String text) {
    JLabel label = new JLabel(text);
    label.setFont(new Font("SansSerif", Font.BOLD, 18));
    label.setForeground(NAVY);
    label.setPreferredSize(new Dimension(100, 58));
    label.setBorder(BorderFactory.createMatteBorder(
        0, 0, 1, 0, new Color(225, 230, 238)));

    return label;
  }

  /**
   * Collects the selected filters and executes the browse use case.
   */
  private void executeSearch() {
    if (!searchButton.isEnabled()) {
      return;
    }

    final String keyword = searchField.getText().trim();

    final String buildingName = buildingBox.getSelectedIndex() > 0
        ? (String) buildingBox.getSelectedItem() : "";

    final Set<FoodType> foodTypes = foodTypeBox.getSelectedIndex() > 0
        ? Set.of(FoodType.valueOf((String) foodTypeBox.getSelectedItem()))
        : Set.of();

    final Set<Subject> subjects = subjectBox.getSelectedIndex() > 0
        ? Set.of(Subject.valueOf((String) subjectBox.getSelectedItem()))
        : Set.of();

    final boolean noRegistrationOnly = noRegistrationBox.isSelected();
    final Double maxDistance = getSelectedDistance();

    if (maxDistance != null && !chooseStartingBuilding()) {
      return;
    }

    final Double latitude = maxDistance == null
        ? null : startingBuilding.getLatitude();

    final Double longitude = maxDistance == null
        ? null : startingBuilding.getLongitude();

    searchButton.setEnabled(false);
    searchButton.setText("Searching...");

    // Execute the use case outside the Swing event dispatch thread.
    SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
      @Override
      protected Void doInBackground() {
        controller.execute(
            keyword,
            buildingName,
            foodTypes,
            subjects,
            noRegistrationOnly,
            maxDistance,
            latitude,
            longitude);

        return null;
      }

      @Override
      protected void done() {
        try {
          get();
        } catch (InterruptedException exception) {
          Thread.currentThread().interrupt();
        } catch (ExecutionException exception) {
          JOptionPane.showMessageDialog(
              BrowseFoodView.this,
              "Search failed: " + exception.getCause().getMessage(),
              "Search Error",
              JOptionPane.ERROR_MESSAGE);
        } finally {
          searchButton.setEnabled(true);
          searchButton.setText("Search");
        }
      }
    };

    worker.execute();
  }

  /**
   * Returns the selected maximum walking distance in meters.
   */
  private Double getSelectedDistance() {
    switch (distanceBox.getSelectedIndex()) {
      case 1:
        return 250.0;
      case 2:
        return 500.0;
      case 3:
        return 1000.0;
      case 4:
        return 2000.0;
      default:
        return null;
    }
  }

  /**
   * Prompts the user to select a starting building.
   */
  private boolean chooseStartingBuilding() {
    String[] names = buildings.stream()
        .map(Building::getBuildingName)
        .distinct()
        .sorted()
        .toArray(String[]::new);

    if (names.length == 0) {
      JOptionPane.showMessageDialog(this, "No buildings available.");
      return false;
    }

    String defaultName = startingBuilding == null
        ? names[0] : startingBuilding.getBuildingName();

    String selectedName = (String) JOptionPane.showInputDialog(
        this,
        "Select your current building:",
        "Starting Location",
        JOptionPane.QUESTION_MESSAGE,
        null,
        names,
        defaultName);

    if (selectedName == null) {
      return false;
    }

    for (Building building : buildings) {
      if (building.getBuildingName().equals(selectedName)) {
        startingBuilding = building;
        return true;
      }
    }

    return false;
  }

  /**
   * Responds to changes in the browse food view model.
   */
  @Override
  public void propertyChange(PropertyChangeEvent event) {
    if ("events".equals(event.getPropertyName())) {
      if (SwingUtilities.isEventDispatchThread()) {
        refreshEvents();
      } else {
        SwingUtilities.invokeLater(this::refreshEvents);
      }
    }
  }

  /**
   * Refreshes the event list using the current view model data.
   */
  private void refreshEvents() {
    eventListModel.clear();

    for (FoodEventDisplayData event : viewModel.getEvents()) {
      eventListModel.addElement(event);
    }

    if (eventListModel.isEmpty()) {
      showEventDetails(null);
    } else {
      eventList.setSelectedIndex(0);
    }
  }

  /**
   * Displays the details of the selected food event.
   */
  private void showEventDetails(FoodEventDisplayData selectedEvent) {
    detailsContent.removeAll();

    if (selectedEvent == null) {
      addDetailText("No matching food events.", false);
    } else {
      JPanel heading = new JPanel();
      heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
      heading.setBackground(new Color(232, 242, 255));
      heading.setBorder(
          BorderFactory.createEmptyBorder(18, 15, 18, 15));
      heading.setAlignmentX(LEFT_ALIGNMENT);

      JLabel eventTitle = new JLabel(selectedEvent.getTitle());
      eventTitle.setFont(new Font("SansSerif", Font.BOLD, 23));
      eventTitle.setForeground(NAVY);

      heading.add(eventTitle);
      heading.add(Box.createVerticalStrut(10));

      JLabel location = new JLabel(
          "⌖  " + selectedEvent.getBuildingName());
      location.setForeground(MUTED);

      heading.add(location);
      detailsContent.add(heading);
      detailsContent.add(Box.createVerticalStrut(25));

      addDetailSection("Description", selectedEvent.getDescription());
      addDetailSection("Room Number", selectedEvent.getRoomNumber());
      addDetailSection("Food Types", selectedEvent.getFoodTypes());
      addDetailSection("Related Subjects", selectedEvent.getRelatedSubjects());
      addDetailSection("Registration", selectedEvent.getRegistrationText());
      addDetailSection("Posted At", selectedEvent.getCreatedAt());
      addDetailSection("Expires At", selectedEvent.getExpiresAt());

      // Retrieve reports for the selected food event.
      viewReportsController.execute(selectedEvent.getEventId());

      if (viewReportsViewModel.isReported()) {

        addDetailSection("Status", "Reported");

        addDetailSection(
            "Reports",
            String.join(
                "\n\n",
                viewReportsViewModel.getReports()
            )
        );

      } else {

        addDetailSection("Reports", "No reports yet.");
      }

      JButton reportButton = new JButton("Report Food Alert");

      reportButton.setAlignmentX(LEFT_ALIGNMENT);

      reportButton.addActionListener(event -> {

        reportView.showReportDialog(
            this,
            selectedEvent.getEventId()
        );

        showEventDetails(eventList.getSelectedValue());
      });

      detailsContent.add(reportButton);
    }

    detailsContent.revalidate();
    detailsContent.repaint();
  }

  private void addDetailText(String text, boolean heading) {
    JLabel label = new JLabel(text);
    label.setAlignmentX(LEFT_ALIGNMENT);
    label.setForeground(heading ? NAVY : MUTED);
    label.setFont(new Font(
        "SansSerif",
        heading ? Font.BOLD : Font.PLAIN,
        heading ? 15 : 14));

    detailsContent.add(label);
    detailsContent.add(Box.createVerticalStrut(6));
  }

  private void addDetailSection(String title, String content) {
    addDetailText(title, true);

    JTextArea textArea = new JTextArea(
        content == null || content.isEmpty()
            ? "Not specified" : content);

    textArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
    textArea.setForeground(MUTED);
    textArea.setEditable(false);
    textArea.setFocusable(false);
    textArea.setOpaque(false);
    textArea.setLineWrap(true);
    textArea.setWrapStyleWord(true);
    textArea.setAlignmentX(LEFT_ALIGNMENT);

    detailsContent.add(textArea);
    detailsContent.add(Box.createVerticalStrut(22));
  }
}