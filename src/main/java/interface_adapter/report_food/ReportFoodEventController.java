package interface_adapter.report_food;

import entity.ReportReason;
import use_case.report_food_event.ReportFoodEventInputBoundary;
import use_case.report_food_event.ReportFoodEventInputData;

/**
 * Controller for reporting a food event.
 */
public class ReportFoodEventController {

  private final ReportFoodEventInputBoundary interactor;

  public ReportFoodEventController(
      ReportFoodEventInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Executes the report food event use case.
   *
   * @param eventId      the ID of the food event being reported
   * @param reason       the selected report reason
   * @param customReason the optional custom reason
   */
  public void execute(
      String eventId,
      ReportReason reason,
      String customReason) {

    ReportFoodEventInputData inputData =
        new ReportFoodEventInputData(
            eventId,
            reason,
            customReason
        );

    interactor.execute(inputData);
  }
}
