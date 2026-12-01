package interface_adapter;

import javax.swing.SwingUtilities;

public class SwingUiDispatcher implements UiDispatcher {

    @Override
    public void dispatch(Runnable update) {
        SwingUtilities.invokeLater(update);
    }
}
