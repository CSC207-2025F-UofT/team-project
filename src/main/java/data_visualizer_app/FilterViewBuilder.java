package data_visualizer_app;

import data_visualizer_app.entity.operation.ComparisonOperator;
import data_visualizer_app.interface_adapter.ViewManagerModel;
import data_visualizer_app.interface_adapter.filter.FilterController;
import data_visualizer_app.interface_adapter.filter.FilterPresenter;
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
 * The view loads the current working set itself each time it is shown.
 */
public class FilterViewBuilder {
    private final WorkingSetDataAccessInterface dataAccessObject;
    private final ViewManagerModel viewManagerModel;

    public FilterViewBuilder(WorkingSetDataAccessInterface dataAccessObject, ViewManagerModel viewManagerModel) {
        this.dataAccessObject = dataAccessObject;
        this.viewManagerModel = viewManagerModel;
    }

    public FilterView build() {
        final FilterViewModel viewModel = new FilterViewModel();
        final ApplyOperationInputBoundary interactor = new ApplyOperationInteractor(
                dataAccessObject, new DefaultDataOperationFactory(), new FilterPresenter(viewModel, viewManagerModel));
        final FilterController controller = new FilterController(interactor);

        final List<OperationPanel> operationPanels = Arrays.asList(
                new ThresholdPanel(controller, getOperatorSymbols()),
                new LogPanel(controller),
                new SortPanel(controller, Arrays.asList("ascending", "descending")));

        return new FilterView(viewModel, controller, operationPanels);
    }

    private static List<String> getOperatorSymbols() {
        final List<String> symbols = new ArrayList<>();
        for (ComparisonOperator operator : ComparisonOperator.values()) {
            symbols.add(operator.getSymbol());
        }
        return symbols;
    }
}
