package frameworks.view;

import interface_adapter.remove_pet.RemovePetController;
import interface_adapter.remove_pet.RemovePetViewModel;
import interface_adapter.remove_pet.RemovePetState;

import javax.swing.*;
import java.awt.Component;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class RemovePetHandler {

    private final RemovePetController controller;
    private final RemovePetViewModel viewModel;
    private final Component parent;
    private final Consumer<String> onSuccess;

    private boolean removalInProgress = false;

    public RemovePetHandler(RemovePetController controller,
                            RemovePetViewModel viewModel,
                            Component parent,
                            Consumer<String> onSuccess) {
        this.controller = controller;
        this.viewModel = viewModel;
        this.parent = parent;
        this.onSuccess = onSuccess;
    }

    // Executes the removal request in a background thread.
    public void removePet(String petId) {
        if (removalInProgress) {
            return;
        }

        removalInProgress = true;

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() {
                controller.removePet(petId);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();

                    RemovePetState state = viewModel.getState();

                    // Update the gallery only after a successful removal.
                    if (state.getError() != null) {
                        JOptionPane.showMessageDialog(
                                parent,
                                state.getError(),
                                "Removal Failed",
                                JOptionPane.ERROR_MESSAGE
                        );
                    } else if (state.getRemovedPetId() != null) {
                        onSuccess.accept(state.getRemovedPetId());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(
                            parent,
                            "Could not confirm pet removal. Please refresh the gallery.",
                            "Removal Failed",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    removalInProgress = false;
                }
            }
        }.execute();
    }
}
