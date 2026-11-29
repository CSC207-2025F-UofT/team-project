package org.example.cocktailcraft.signup;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.example.cocktailcraft.interface_adapter.signup.SignupController;
import org.example.cocktailcraft.interface_adapter.signup.SignupPresenter;
import org.example.cocktailcraft.interface_adapter.signup.SignupState;
import org.example.cocktailcraft.interface_adapter.signup.SignupViewModel;
import org.example.cocktailcraft.use_case.signup.SignupInputBoundary;
import org.example.cocktailcraft.use_case.signup.SignupInputData;
import org.example.cocktailcraft.use_case.signup.SignupOutputData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SignupInterfaceAdapterTest {

    @Test
    void controllerPassesInputDataTest() {
        AtomicReference<SignupInputData> receivedData =
                new AtomicReference<>();

        SignupInputBoundary interactor = receivedData::set;

        SignupController controller =
                new SignupController(interactor);

        controller.execute("alice", "password123", "password123");

        SignupInputData inputData = receivedData.get();

        assertNotNull(inputData);
        assertEquals("alice", inputData.getUsername());
        assertEquals("password123", inputData.getPassword());
        assertEquals("password123", inputData.getConfirmation());
    }

    @Test
    void initialStateTest() {
        SignupViewModel viewModel = new SignupViewModel();

        SignupState state = viewModel.getState();

        assertEquals("", state.getUsername());
        assertEquals("", state.getErrorMessage());
        assertFalse(state.isSignupSuccessful());
    }

    @Test
    void presenterSuccessTest() {
        SignupViewModel viewModel = new SignupViewModel();
        SignupPresenter presenter = new SignupPresenter(viewModel);

        AtomicInteger notifications = new AtomicInteger(0);

        viewModel.addListener(() -> {
            assertTrue(viewModel.getState().isSignupSuccessful());
            assertEquals("alice", viewModel.getState().getUsername());
            notifications.incrementAndGet();
        });

        presenter.prepareSuccessView(new SignupOutputData("alice"));

        SignupState state = viewModel.getState();

        assertEquals("alice", state.getUsername());
        assertEquals("", state.getErrorMessage());
        assertTrue(state.isSignupSuccessful());
        assertEquals(1, notifications.get());
    }

    @Test
    void presenterFailureTest() {
        SignupViewModel viewModel = new SignupViewModel();
        SignupPresenter presenter = new SignupPresenter(viewModel);

        AtomicInteger notifications = new AtomicInteger(0);

        viewModel.addListener(() -> notifications.incrementAndGet());

        presenter.prepareFailView("Username already exists.");

        SignupState state = viewModel.getState();

        assertEquals("", state.getUsername());
        assertEquals("Username already exists.", state.getErrorMessage());
        assertFalse(state.isSignupSuccessful());
        assertEquals(1, notifications.get());
    }

    @Test
    void successClearsPreviousErrorTest() {
        SignupViewModel viewModel = new SignupViewModel();
        SignupPresenter presenter = new SignupPresenter(viewModel);

        presenter.prepareFailView("Passwords do not match.");
        presenter.prepareSuccessView(new SignupOutputData("alice"));

        SignupState state = viewModel.getState();

        assertEquals("", state.getErrorMessage());
        assertEquals("alice", state.getUsername());
        assertTrue(state.isSignupSuccessful());
    }

    @Test
    void failureClearsPreviousSuccessTest() {
        SignupViewModel viewModel = new SignupViewModel();
        SignupPresenter presenter = new SignupPresenter(viewModel);

        presenter.prepareSuccessView(new SignupOutputData("alice"));
        presenter.prepareFailView("Username already exists.");

        SignupState state = viewModel.getState();

        assertEquals("", state.getUsername());
        assertEquals("Username already exists.", state.getErrorMessage());
        assertFalse(state.isSignupSuccessful());
    }

    @Test
    void multipleListenersTest() {
        SignupViewModel viewModel = new SignupViewModel();

        AtomicInteger firstListener = new AtomicInteger(0);
        AtomicInteger secondListener = new AtomicInteger(0);

        viewModel.addListener(() -> firstListener.incrementAndGet());
        viewModel.addListener(() -> secondListener.incrementAndGet());

        viewModel.notifyStateChanged();

        assertEquals(1, firstListener.get());
        assertEquals(1, secondListener.get());
    }
}
