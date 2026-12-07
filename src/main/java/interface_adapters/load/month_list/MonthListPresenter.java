package interface_adapters.load.month_list;

import usecases.load_month_list.LoadMonthListOutputBoundary;
import usecases.load_month_list.LoadMonthListOutputData;

import java.util.ArrayList;

public class MonthListPresenter implements LoadMonthListOutputBoundary {
    private final MonthListViewModel viewModel;

    public MonthListPresenter(MonthListViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void setMonthList(LoadMonthListOutputData outputData) {
        if (outputData.isSuccess()) {
            ArrayList<String> monthList = outputData.getMonthList();
            monthList.sort(null);
            String[] months = outputData.getMonthList().toArray(new String[0]);

            viewModel.getState().setMonths(months);
            viewModel.getState().setFailFlag(false);
            viewModel.getState().setUsername(outputData.getUsername());
            viewModel.getState().setSourceMessage(outputData.isFromSavedGames()
                    ? "Loaded from saved games"
                    : "Downloaded from Chess.com and saved");
            viewModel.notifyStateChanged();
        } else {
            viewModel.getState().setFailFlag(true);
            viewModel.getState().setSourceMessage("");
            viewModel.notifyStateChanged();
        }
    }
}
