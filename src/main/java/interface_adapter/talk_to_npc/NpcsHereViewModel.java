package interface_adapter.talk_to_npc;

import interface_adapter.ViewModel;

/**
 * The view model behind the talk buttons. The TalkToNpcPresenter puts
 * the characters at the player's building in here, and every TalkPanel
 * listens and redraws its buttons.
 *
 * It is not a screen of its own, so its name is never shown as a card.
 */
public class NpcsHereViewModel extends ViewModel<NpcsHereState> {

    public NpcsHereViewModel() {
        super("npcs here");
        setState(new NpcsHereState());
    }
}
