package use_case.history;

import entity.EventType;
import entity.PantryEvent;
import entity.Quantity;
import entity.Unit;
import entity.WasteStats;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;


class HistoryInteractorTest {

  private InMemoryHistoryDataAccessObject dao;
  private TestPresenter presenter;
  private HistoryInteractor interactor;

  private final LocalDate date = LocalDate.of(2026, 11, 20);

  @BeforeEach
  void setUp() {
    dao = new InMemoryHistoryDataAccessObject();
    presenter = new TestPresenter();
    interactor = new HistoryInteractor(dao, presenter);
  }

  @Test
  void testWasteStatistics() {
    record("1", "Apple", EventType.PURCHASED, date);
    record("2", "Apple", EventType.PURCHASED, date);
    record("3", "Apple", EventType.PURCHASED, date);

    record("1", "Apple", EventType.DISCARDED, date);
    record("2", "Apple", EventType.USED, date);
    record("3", "Apple", EventType.DISCARDED, date);

    interactor.execute(new HistoryInputData(null, null));

    assertNotNull(presenter.outputData);
    WasteStats stats = presenter.outputData.getWasteStats().get(0);

    assertEquals(3, stats.getTimesPurchased());
    assertEquals(1, stats.getTimesUsed());
    assertEquals(2, stats.getTimesDiscarded());
    assertEquals(2.0 / 3, stats.wasteRate(), 0.0001);
    assertTrue(stats.isFrequentlyWasted());
  }

  @Test
  void testDeletedItemExcluded() {
    record("1", "Milk", EventType.PURCHASED, date);
    record("2", "Milk", EventType.PURCHASED, date);

    record("1", "Milk", EventType.DELETED, date);
    record("2", "Milk", EventType.DISCARDED, date);

    interactor.execute(new HistoryInputData(null, null));

    WasteStats stats = presenter.outputData.getWasteStats().get(0);

    assertEquals(1, stats.getTimesPurchased());
    assertEquals(1, stats.getTimesDiscarded());
    assertEquals(1.0, stats.wasteRate(), 0.0001);
    assertEquals(4, presenter.outputData.getEvents().size());
  }

  @Test
  void testDateFiltering() {
    record("1", "Apple", EventType.PURCHASED, date);
    record("2", "Apple", EventType.PURCHASED, date.plusDays(1));
    record("3", "Apple", EventType.PURCHASED, date.plusDays(2));

    interactor.execute(new HistoryInputData(
            date.plusDays(1), date.plusDays(1)));

    assertEquals(1, presenter.outputData.getEvents().size());

    WasteStats stats = presenter.outputData.getWasteStats().get(0);
    assertEquals(3, stats.getTimesPurchased());
  }

  @Test
  void testInvalidDateRange() {
    interactor.execute(new HistoryInputData(
            date.plusDays(1), date));

    assertNotNull(presenter.error);
    assertNull(presenter.outputData);
  }

  @Test
  void testEmptyHistory() {
    interactor.execute(new HistoryInputData(null, null));

    assertNotNull(presenter.outputData);
    assertTrue(presenter.outputData.getEvents().isEmpty());
    assertTrue(presenter.outputData.getWasteStats().isEmpty());
  }

  @Test
  void testFoodNameNormalization() {
    record("1", "Apple", EventType.PURCHASED, date);
    record("2", "APPLE", EventType.PURCHASED, date);
    record("3", " apple ", EventType.PURCHASED, date);

    interactor.execute(new HistoryInputData(null, null));

    assertEquals(1, presenter.outputData.getWasteStats().size());
    assertEquals(3, presenter.outputData.getWasteStats()
            .get(0).getTimesPurchased());
  }

  private void record(String itemId, String name,
                      EventType type, LocalDate occurredAt) {
    PantryEvent event = new PantryEvent(
            itemId + "-" + type,
            itemId,
            name,
            new Quantity(1, Unit.COUNT),
            type,
            occurredAt
    );

    dao.record(event);
  }

  private static class TestPresenter
          implements HistoryOutputBoundary {

    private HistoryOutputData outputData;
    private String error;

    @Override
    public void prepareSuccessView(HistoryOutputData outputData) {
      this.outputData = outputData;
    }

    @Override
    public void prepareFailView(String error) {
      this.error = error;
    }
  }
}
