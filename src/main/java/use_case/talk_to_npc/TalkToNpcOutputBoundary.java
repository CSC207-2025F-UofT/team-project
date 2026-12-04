package use_case.talk_to_npc;

/**
 * Implemented by the TalkToNpcPresenter. The interactor calls one of
 * these depending on what happened.
 */
public interface TalkToNpcOutputBoundary {

    /** Who is at the player's building: show a Talk button for each of them. */
    void prepareNpcsHereView(NpcsHereOutputData outputData);

    /**
     * A conversation started, or a response led to its next step: show
     * what the character says and the responses.
     */
    void prepareDialogueView(StartTalkOutputData outputData);

    /** The player picked a response: show what happened and the new stats. */
    void prepareResultView(ChooseOptionOutputData outputData);

    /** Something went wrong (for example, there is no game to play). */
    void prepareFailView(String errorMessage);

    /** The conversation is over: go back to the game screen. */
    void prepareGameView();
}
