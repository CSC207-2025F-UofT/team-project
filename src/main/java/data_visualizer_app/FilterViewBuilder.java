package data_visualizer_app;

import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.WorkingSet;
import data_visualizer_app.entity.operation.ComparisonOperator;
import data_visualizer_app.interface_adapter.filter.FilterController;
import data_visualizer_app.interface_adapter.filter.FilterPresenter;
import data_visualizer_app.interface_adapter.filter.FilterState;
import data_visualizer_app.interface_adapter.filter.FilterViewModel;
import data_visualizer_app.use_case.filter.ApplyOperationInputBoundary;
import data_visualizer_app.use_case.filter.ApplyOperationInteractor;
import data_visualizer_app.use_case.filter.DefaultDataOperationFactory;
import data_visualizer_app.use_case.filter.WorkingSetDataAccessInterface;
import data_visualizer_app.view.filter.FilterView;
import data_visualizer_app.view.filter.LogPanel;
import data_visualizer_app.view.filter.OperationPanel;
import data_visualizer_app.view.filter.SortPanel;
import data_visualizer_app.view.filter.ThresholdPanel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Connects every layer of the filter use case and creates its view.
 * {@link AppBuilder} can add the view with {@code cardPanel.add(view, FilterViewModel.VIEW_NAME)}.
 */
public class FilterViewBuilder {
    private final WorkingSetDataAccessInterface dataAccessObject;
    private final FilterViewModel viewModel = new FilterViewModel();

    public FilterViewBuilder(WorkingSetDataAccessInterface dataAccessObject) {
        this.dataAccessObject = dataAccessObject;
    }

    public FilterView build() {
        final ApplyOperationInputBoundary interactor = new ApplyOperationInteractor(
                dataAccessObject, new DefaultDataOperationFactory(), new FilterPresenter(viewModel));
        final FilterController controller = new FilterController(interactor);

        final List<OperationPanel> operationPanels = Arrays.asList(
                new ThresholdPanel(controller, getOperatorSymbols()),
                new LogPanel(controller),
                new SortPanel(controller, Arrays.asList("ascending", "descending")));

        loadInitialState();
        return new FilterView(viewModel, operationPanels);
    }

    /** Returns the view model, so the view can be updated when another use case changes the working set. */
    public FilterViewModel getViewModel() {
        return viewModel;
    }

    private void loadInitialState() {
        final WorkingSet workingSet = dataAccessObject.getWorkingSet();
        if (workingSet != null) {
            final DataTable data = workingSet.getData();
            viewModel.setState(new FilterState(data.getColumnNames(), data.getRows(), "", true));
        }
    }

    private static List<String> getOperatorSymbols() {
        final List<String> symbols = new ArrayList<>();
        for (ComparisonOperator operator : ComparisonOperator.values()) {
            symbols.add(operator.getSymbol());
        }
        return symbols;
    }
}
