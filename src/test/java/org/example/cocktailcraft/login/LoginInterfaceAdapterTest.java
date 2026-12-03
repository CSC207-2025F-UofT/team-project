package org.example.cocktailcraft.login;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.example.cocktailcraft.interface_adapter.login.LoginController;
import org.example.cocktailcraft.interface_adapter.login.LoginPresenter;
import org.example.cocktailcraft.interface_adapter.login.LoginState;
import org.example.cocktailcraft.interface_adapter.login.LoginViewModel;
import org.example.cocktailcraft.use_case.login.LoginInputBoundary;
import org.example.cocktailcraft.use_case.login.LoginInputData;
import org.example.cocktailcraft.use_case.login.LoginOutputData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoginInterfaceAdapterTest {

    @Test
    void controllerPassesInputDataTest() {
        AtomicReference<LoginInputData> receivedData =
                new AtomicReference<>();

        LoginInputBoundary interactor = receivedData::set;

        LoginController controller =
                new LoginController(interactor);

        controller.execute("alice", "password123");

        LoginInputData inputData = receivedData.get();

        assertNotNull(inputData);
        assertEquals("alice", inputData.getUsername());
        assertEquals("password123", inputData.getPassword());
    }

    @Test
    void initialStateTest() {
        LoginViewModel viewModel = new LoginViewModel();

        LoginState state = viewModel.getState();

        assertEquals("", state.getUsername());
        assertEquals("", state.getErrorMessage());
        assertFalse(state.isLoginSuccessful());
    }

    @Test
    void presenterSuccessTest() {
        LoginViewModel viewModel = new LoginViewModel();
        LoginPresenter presenter = new LoginPresenter(viewModel);

        AtomicInteger notifications = new AtomicInteger(0);

        viewModel.addListener(() -> {
            assertTrue(viewModel.getState().isLoginSuccessful());
            assertEquals("alice", viewModel.getState().getUsername());
            notifications.incrementAndGet();
        });

        presenter.prepareSuccessView(new LoginOutputData("alice"));

        LoginState state = viewModel.getState();

        assertEquals("alice", state.getUsername());
        assertEquals("", state.getErrorMessage());
        assertTrue(state.isLoginSuccessful());
        assertEquals(1, notifications.get());
    }

    @Test
    void presenterFailureTest() {
        LoginViewModel viewModel = new LoginViewModel();
        LoginPresenter presenter = new LoginPresenter(viewModel);

        AtomicInteger notifications = new AtomicInteger(0);

        viewModel.addListener(notifications::incrementAndGet);

        presenter.prepareFailView("Invalid username or password.");

        LoginState state = viewModel.getState();

        assertEquals("", state.getUsername());
        assertEquals("Invalid username or password.",
                state.getErrorMessage());
        assertFalse(state.isLoginSuccessful());
        assertEquals(1, notifications.get());
    }

    @Test
    void successClearsPreviousErrorTest() {
        LoginViewModel viewModel = new LoginViewModel();
        LoginPresenter presenter = new LoginPresenter(viewModel);

        presenter.prepareFailView("Invalid username or password.");
        presenter.prepareSuccessView(new LoginOutputData("alice"));

        LoginState state = viewModel.getState();

        assertEquals("", state.getErrorMessage());
        assertEquals("alice", state.getUsername());
        assertTrue(state.isLoginSuccessful());
    }

    @Test
    void failureClearsPreviousSuccessTest() {
        LoginViewModel viewModel = new LoginViewModel();
        LoginPresenter presenter = new LoginPresenter(viewModel);

        presenter.prepareSuccessView(new LoginOutputData("alice"));
        presenter.prepareFailView("Invalid username or password.");

        LoginState state = viewModel.getState();

        assertEquals("", state.getUsername());
        assertEquals("Invalid username or password.",
                state.getErrorMessage());
        assertFalse(state.isLoginSuccessful());
    }

    @Test
    void multipleListenersTest() {
        LoginViewModel viewModel = new LoginViewModel();

        AtomicInteger firstListener = new AtomicInteger(0);
        AtomicInteger secondListener = new AtomicInteger(0);

        viewModel.addListener(firstListener::incrementAndGet);
        viewModel.addListener(secondListener::incrementAndGet);

        viewModel.notifyStateChanged();

        assertEquals(1, firstListener.get());
        assertEquals(1, secondListener.get());
    }
}
