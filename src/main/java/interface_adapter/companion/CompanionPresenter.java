package interface_adapter.companion;

import use_case.companion.CompanionService;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

public final class CompanionPresenter {
    private final Consumer<CompanionViewModel> display;

    public CompanionPresenter(Consumer<CompanionViewModel> display) { this.display = display; }

    public void present(CompanionService service, String message) {
        CompanionViewModel model = new CompanionViewModel(service.getState().getUserName(),
                service.getState().getProgress(), service.stage(), message);
        SwingUtilities.invokeLater(() -> display.accept(model));
    }
}
