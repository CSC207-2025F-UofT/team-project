package interface_adapters.load.month_list;

import usecases.load_user.LoadUserOutputBoundary;
import usecases.load_user.LoadUserOutputData;

public class MonthListPresenter implements LoadUserOutputBoundary {
    private final MonthListViewModel viewModel;

    public MonthListPresenter(MonthListViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void setMonthList(LoadUserOutputData outputData) {
        if (outputData.isSuccess() && !outputData.isSameUser()) {
            String[] months = outputData.getMonthList().toArray(new String[0]);
            viewModel.getState().setMonths(months);
            viewModel.getState().setFailFlag(false);
            viewModel.notifyStateChanged();
        } else {
            viewModel.getState().setFailFlag(true);
            viewModel.notifyStateChanged();
        }
    }
}
