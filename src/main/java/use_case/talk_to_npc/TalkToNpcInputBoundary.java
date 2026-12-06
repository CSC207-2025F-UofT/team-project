package use_case.talk_to_npc;

/**
 * What the player can do in a conversation. Called by the
 * TalkToNpcController and implemented by the TalkToNpcInteractor.
 *
 * A conversation has three steps: walk up to someone, say something
 * back (maybe more than once), and walk away. Before any of that, the
 * game needs to know who is around to talk to.
 */
public interface TalkToNpcInputBoundary {

    /**
     * Finds the characters at the building the player is in, so the
     * screen can show a Talk button for each of them. Called whenever the
     * player may have moved. It never fails: if there is no game or
     * nobody is around, the answer is simply an empty list.
     */
    void lookAround();

    /** The player starts talking to a character. */
    void start(StartTalkInputData inputData);

    /** The player picks one of the responses on screen. */
    void choose(ChooseOptionInputData inputData);

    /** The player is done reading and goes back to the game screen. */
    void leave();
}
