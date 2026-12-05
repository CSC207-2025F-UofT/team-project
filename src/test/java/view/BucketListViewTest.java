package view;

import static org.junit.jupiter.api.Assertions.*;

import data_access.InMemoryPassportDataAccessObject;
import data_access.InMemoryUserDataAccessObject;
import entities.Dish;
import entities.User;
import interface_adapter.ViewManagerModel;
import interface_adapter.bucket_list.BucketListController;
import interface_adapter.bucket_list.BucketListPresenter;
import interface_adapter.bucket_list.BucketListViewModel;
import interface_adapter.discover_dishes.DiscoverDishesController;
import interface_adapter.discover_dishes.DiscoverDishesPresenter;
import interface_adapter.discover_dishes.DiscoverDishesViewModel;
import interface_adapter.discover_dishes.DishCardData;
import interface_adapter.discover_dishes.OpenDiscoverDishesPresenter;
import interface_adapter.login.LoginViewModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.DishData;
import use_case.bucket_list.BucketListInteractor;
import use_case.discover_dishes.DiscoverDishesInputData;
import use_case.discover_dishes.DiscoverDishesOutputData;
import use_case.open_discover_dishes.OpenDiscoverDishesInteractor;

class BucketListViewTest {
    @Test
    void enterInDishFieldSubmitsTheSameRequestAsSearch() throws Exception {
        SwingUtilities.invokeAndWait(
                () -> {
                    DiscoverDishesView view =
                            new DiscoverDishesView(
                                    new DiscoverDishesViewModel(),
                                    Map.of("MEX", "Mexico"),
                                    null,
                                    null);
                    List<DiscoverDishesInputData> requests = new java.util.ArrayList<>();
                    view.setDiscoverDishesController(new DiscoverDishesController(requests::add));
                    JLabel label =
                            descendants(view, JLabel.class).stream()
                                    .filter(item -> "Dish".equals(item.getText()))
                                    .findFirst()
                                    .orElseThrow();
                    JTextField dish = (JTextField) label.getLabelFor();
                    assertTrue(dish.getText().isEmpty());
                    dish.setText("Tacos");
                    dish.postActionEvent();
                    descendants(view, JButton.class).stream()
                            .filter(button -> "Search".equals(button.getText()))
                            .findFirst()
                            .orElseThrow()
                            .doClick(0);
                    assertEquals(2, requests.size());
                    for (DiscoverDishesInputData request : requests) {
                        assertEquals("Tacos", request.getSearchTarget());
                        assertTrue(request.getSearchByDish());
                        assertEquals(1, request.getPage());
                    }
                });
    }

    @Test
    void freshSearchClearsThePreviousQueryPageAndDisplayedResults() throws Exception {
        SwingUtilities.invokeAndWait(
                () -> {
                    DiscoverDishesViewModel model = new DiscoverDishesViewModel();
                    BucketListViewModel bucket = new BucketListViewModel();
                    BucketListController controller =
                            new BucketListController(
                                    new BucketListInteractor(
                                            new InMemoryPassportDataAccessObject(),
                                            new BucketListPresenter(bucket)));
                    DiscoverDishesView view =
                            new DiscoverDishesView(
                                    model, Map.of("ITA", "Italy"), controller, bucket);
                    view.openForUser("andy");
                    JLabel dishLabel =
                            descendants(view, JLabel.class).stream()
                                    .filter(
                                            item ->
                                                    DiscoverDishesViewModel.DISH_INPUT_LABEL.equals(
                                                            item.getText()))
                                    .findFirst()
                                    .orElseThrow();
                    JTextField query = (JTextField) dishLabel.getLabelFor();
                    JTextField page =
                            descendants(view, JTextField.class).stream()
                                    .filter(field -> "1".equals(field.getText()))
                                    .findFirst()
                                    .orElseThrow();
                    query.setText("Soup");
                    page.setText("3");
                    model.getState().setSearchTarget("Soup");
                    model.getState().setSearchByDish(true);
                    view.stateChanged(
                            new DishCardData("1", "Soup", "ITA", null, null, "", false), 0);

                    view.resetSearch("ITA");

                    assertEquals("", query.getText());
                    assertEquals("1", page.getText());
                    assertEquals(1, model.getState().getPage());
                    assertEquals("ITA", model.getState().getSearchTarget());
                    JButton picker =
                            descendants(view, JButton.class).stream()
                                    .filter(button -> "Italy".equals(button.getText()))
                                    .findFirst()
                                    .orElseThrow();
                    assertFalse(model.getState().getSearchByDish());
                    assertTrue(descendants(view, DishCardPanel.class).isEmpty());

                    view.resetSearch("UNKNOWN");
                    assertEquals(DiscoverDishesViewModel.COUNTRY_LABEL, picker.getText());
                    assertEquals("", model.getState().getSearchTarget());

                    view.resetSearch("ITA");
                    view.resetSearch();
                    assertEquals(DiscoverDishesViewModel.COUNTRY_LABEL, picker.getText());
                    assertEquals("", model.getState().getSearchTarget());
                });
    }

    @Test
    void existingSearchCardFollowsTheActiveUserOnEveryVisit() throws Exception {
        SwingUtilities.invokeAndWait(
                () -> {
                    BucketListViewModel bucketModel = new BucketListViewModel();
                    BucketListController controller =
                            new BucketListController(
                                    new BucketListInteractor(
                                            new InMemoryPassportDataAccessObject(),
                                            new BucketListPresenter(bucketModel)));
                    DiscoverDishesViewModel model = new DiscoverDishesViewModel();
                    DiscoverDishesView view =
                            new DiscoverDishesView(
                                    model, Map.of("ITA", "Italy"), controller, bucketModel);
                    Dish dish = new Dish("10", "Soup", "ITA", null, null, "Cook.", false);
                    InMemoryUserDataAccessObject users = new InMemoryUserDataAccessObject();
                    users.save(new User("andy", "andrew", "pw"));
                    users.save(new User("brian", "bri", "pw"));
                    ViewManagerModel navigation = new ViewManagerModel();
                    OpenDiscoverDishesInteractor open =
                            new OpenDiscoverDishesInteractor(
                                    users, new OpenDiscoverDishesPresenter(model, navigation));
                    open.execute();
                    assertEquals(LoginViewModel.VIEW_NAME, navigation.getCurrentViewName());
                    users.setCurrentUsername("andrew");
                    open.execute();
                    assertEquals(
                            DiscoverDishesViewModel.VIEW_NAME, navigation.getCurrentViewName());
                    new DiscoverDishesPresenter(model)
                            .prepareSuccessView(
                                    new DiscoverDishesOutputData(new DishData(dish), 0));
                    DishCardPanel card =
                            Arrays.stream(view.getComponents())
                                    .filter(c -> c instanceof DishCardPanel)
                                    .map(c -> (DishCardPanel) c)
                                    .findFirst()
                                    .orElseThrow();
                    JButton star =
                            Arrays.stream(card.getComponents())
                                    .filter(c -> c instanceof JButton)
                                    .map(c -> (JButton) c)
                                    .filter(b -> b.getText().equals("☆"))
                                    .findFirst()
                                    .orElseThrow();
                    assertEquals(Color.BLACK, star.getForeground());
                    star.doClick();
                    assertEquals("★", star.getText());
                    assertTrue(bucketModel.getSavedStatuses().get(0));

                    users.setCurrentUsername("bri");
                    open.execute();
                    assertEquals("☆", star.getText());
                    assertFalse(bucketModel.getSavedStatuses().get(0));
                    users.setCurrentUsername("andrew");
                    open.execute();
                    assertEquals("★", star.getText());
                    star.doClick();
                    assertFalse(bucketModel.getSavedStatuses().get(0));
                    assertEquals("☆", star.getText());
                });
    }

    @Test
    void savedListScrollsAndUnstarringUpdatesBothViews() throws Exception {
        SwingUtilities.invokeAndWait(
                () -> {
                    BucketListViewModel bucketModel = new BucketListViewModel();
                    BucketListController controller =
                            new BucketListController(
                                    new BucketListInteractor(
                                            new InMemoryPassportDataAccessObject(),
                                            new BucketListPresenter(bucketModel)));
                    DiscoverDishesViewModel model = new DiscoverDishesViewModel();
                    Map<String, String> countries = Map.of("ITA", "Italy");
                    DiscoverDishesView view =
                            new DiscoverDishesView(model, countries, controller, bucketModel);
                    view.openForUser("andy");
                    for (int i = 0; i < 8; i++) {
                        DishCardData dish =
                                new DishCardData(
                                        "id" + i,
                                        "Dish " + i,
                                        "ITA",
                                        null,
                                        null,
                                        "Simmer " + i,
                                        false);
                        controller.setSaved("andy", dish, true);
                        if (i == 0) {
                            model.notifyStateChanged(dish, 0);
                        }
                    }
                    controller.loadItems("andy");
                    JScrollPane scroll =
                            BucketListDialog.createList(
                                    "andy",
                                    controller,
                                    countries,
                                    bucketModel.getItems(),
                                    () -> view.openForUser("andy"));
                    scroll.setSize(scroll.getPreferredSize());
                    scroll.doLayout();
                    assertTrue(scroll.getVerticalScrollBar().isVisible());
                    List<DishCardPanel> cards = descendants(scroll, DishCardPanel.class);
                    assertEquals(8, cards.size());
                    assertEquals("Simmer 0", cards.get(0).getDish().instruction);
                    assertTrue(
                            descendants(cards.get(0), JLabel.class).stream()
                                    .anyMatch(label -> "Italy".equals(label.getText())));
                    assertEquals(
                            8,
                            descendants(scroll, JLabel.class).stream()
                                    .filter(
                                            label ->
                                                    ("Saved on " + LocalDate.now())
                                                            .equals(label.getText()))
                                    .count());

                    for (DishCardPanel card : cards) {
                        descendants(card, JButton.class).stream()
                                .filter(b -> "★".equals(b.getText()))
                                .findFirst()
                                .orElseThrow()
                                .doClick();
                    }
                    controller.loadItems("andy");
                    assertTrue(bucketModel.getItems().isEmpty());
                    assertTrue(descendants(scroll, DishCardPanel.class).isEmpty());
                    assertTrue(
                            descendants(scroll, JLabel.class).stream()
                                    .anyMatch(
                                            label ->
                                                    "Your bucket list is empty."
                                                            .equals(label.getText())));
                    assertTrue(
                            descendants(view, JButton.class).stream()
                                    .anyMatch(b -> "☆".equals(b.getText())));
                });
    }

    private static <T extends Component> List<T> descendants(Container parent, Class<T> type) {
        List<T> result =
                Arrays.stream(parent.getComponents())
                        .filter(type::isInstance)
                        .map(type::cast)
                        .collect(Collectors.toList());
        for (Component child : parent.getComponents()) {
            if (child instanceof Container) {
                result.addAll(descendants((Container) child, type));
            }
        }
        return result;
    }
}
