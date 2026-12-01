package adapters.presenter;

import adapters.viewmodel.CastViewModel;
import adapters.viewmodel.ViewState;
import yuhangusecase.castspell.CastOutputData;

public class CastPresenter {
    private final ViewState<CastViewModel> viewState;

    public CastPresenter(ViewState<CastViewModel> viewState) {
        this.viewState = viewState;
    }

    public void presentCastSubmitting() {
        viewState.setState(new CastViewModel(
                "Sending cast...",
                true,
                false
        ));
    }

    public void presentCastSent(CastOutputData outputData) {
        String message =
                "You cast " + outputData.getSpellName()
                        + ". Waiting for your opponent's response.";

        viewState.setState(new CastViewModel(
                message,
                true,
                false
        ));
    }

    public void presentCastReceived(CastOutputData outputData) {
        String message =
                outputData.getPlayerName()
                        + " cast " + outputData.getSpellName()
                        + " toward " + outputData.getDirection()
                        + ". Choose a response.";

        viewState.setState(new CastViewModel(
                message,
                true,
                true
        ));
    }

    public void presentCastFinished() {
        viewState.setState(CastViewModel.idle());
    }
}
