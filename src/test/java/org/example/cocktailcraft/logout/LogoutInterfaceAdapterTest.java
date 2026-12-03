package org.example.cocktailcraft.logout;

import java.util.concurrent.atomic.AtomicInteger;

import org.example.cocktailcraft.data_access.InMemorySessionDataAccessObject;
import org.example.cocktailcraft.interface_adapter.logout.LogoutController;
import org.example.cocktailcraft.interface_adapter.logout.LogoutPresenter;
import org.example.cocktailcraft.interface_adapter.logout.LogoutState;
import org.example.cocktailcraft.interface_adapter.logout.LogoutViewModel;
import org.example.cocktailcraft.use_case.logout.LogoutInputBoundary;
import org.example.cocktailcraft.use_case.logout.LogoutInteractor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LogoutInterfaceAdapterTest {

    @Test
    void controllerExecutesInteractorTest() {
        AtomicInteger executions = new AtomicInteger(0);

        LogoutInputBoundary interactor = executions::incrementAndGet;

        LogoutController controller =
                new LogoutController(interactor);

        controller.execute();

        assertEquals(1, executions.get());
    }

    @Test
    void initialStateTest() {
        LogoutViewModel viewModel = new LogoutViewModel();

        LogoutState state = viewModel.getState();

        assertFalse(state.isLogoutSuccessful());
    }

    @Test
    void presenterSuccessTest() {
        LogoutViewModel viewModel = new LogoutViewModel();
        LogoutPresenter presenter = new LogoutPresenter(viewModel);

        AtomicInteger notifications = new AtomicInteger(0);

        viewModel.addListener(() -> {
            assertTrue(viewModel.getState().isLogoutSuccessful());
            notifications.incrementAndGet();
        });

        presenter.prepareSuccessView();

        assertTrue(viewModel.getState().isLogoutSuccessful());
        assertEquals(1, notifications.get());
    }

    @Test
    void multipleListenersTest() {
        LogoutViewModel viewModel = new LogoutViewModel();

        AtomicInteger firstListener = new AtomicInteger(0);
        AtomicInteger secondListener = new AtomicInteger(0);

        viewModel.addListener(firstListener::incrementAndGet);
        viewModel.addListener(secondListener::incrementAndGet);

        viewModel.notifyStateChanged();

        assertEquals(1, firstListener.get());
        assertEquals(1, secondListener.get());
    }

    @Test
    void completeLogoutFlowTest() {
        InMemorySessionDataAccessObject sessionDAO =
                new InMemorySessionDataAccessObject();

        sessionDAO.setCurrentUserId("user-001");

        LogoutViewModel viewModel = new LogoutViewModel();
        LogoutPresenter presenter = new LogoutPresenter(viewModel);

        LogoutInteractor interactor =
                new LogoutInteractor(sessionDAO, presenter);

        LogoutController controller =
                new LogoutController(interactor);

        AtomicInteger notifications = new AtomicInteger(0);

        viewModel.addListener(() -> {
            assertFalse(sessionDAO.isLoggedIn());
            assertNull(sessionDAO.getCurrentUserId());
            assertTrue(viewModel.getState().isLogoutSuccessful());
            notifications.incrementAndGet();
        });

        controller.execute();

        assertFalse(sessionDAO.isLoggedIn());
        assertNull(sessionDAO.getCurrentUserId());
        assertTrue(viewModel.getState().isLogoutSuccessful());
        assertEquals(1, notifications.get());
    }
}
