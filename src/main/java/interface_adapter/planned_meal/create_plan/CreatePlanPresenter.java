package interface_adapter.planned_meal.create_plan;

import use_case.planned_meal.create_plan.CreatePlanOutputBoundary;
import use_case.planned_meal.create_plan.CreatePlanOutputData;

import java.util.Objects;

/** Publishes Create Plan results and errors through the view model. */
public class CreatePlanPresenter implements CreatePlanOutputBoundary {

    private final CreatePlanViewModel viewModel;

    public CreatePlanPresenter(CreatePlanViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel);
    }

    @Override
    public void prepareSuccessView(CreatePlanOutputData outputData) {
        viewModel.update(
                outputData.getPlanId(),
                outputData.getDate(),
                "");
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.update(null, null, errorMessage);
    }
}
