package org.example.cocktailcraft.interface_adapter.logout;

import org.example.cocktailcraft.use_case.logout.LogoutOutputBoundary;

public class LogoutPresenter implements LogoutOutputBoundary {

    private final LogoutViewModel logoutViewModel;

    public LogoutPresenter(LogoutViewModel logoutViewModel) {
        this.logoutViewModel = logoutViewModel;
    }

    @Override
    public void prepareSuccessView() {
        final LogoutState state = new LogoutState();

        state.setLogoutSuccessful(true);

        logoutViewModel.setState(state);
        logoutViewModel.notifyStateChanged();
    }
}
