package org.example.cocktailcraft.interface_adapter.logout;

import org.example.cocktailcraft.use_case.logout.LogoutInputBoundary;

public class LogoutController {

    private final LogoutInputBoundary logoutInteractor;

    public LogoutController(LogoutInputBoundary logoutInteractor) {
        this.logoutInteractor = logoutInteractor;
    }

    public void execute() {
        logoutInteractor.execute();
    }
}
