package adapters.controller;

import entity.board.Direction;
import usecase.castresponse.CastResponseInput;
import usecase.castresponse.CastResponseInputBoundary;

public final class CastResponseController {
    private final CastResponseInputBoundary input;

    public CastResponseController(CastResponseInputBoundary input) {
        this.input = input;
    }

    public void redirect(int handIndex, Direction direction, long revision) {
        input.execute(new CastResponseInput(handIndex, 0, 0, direction, revision));
    }

    public void deflect(int handIndex, int target, long revision) {
        input.execute(new CastResponseInput(handIndex, 0, 0, null, revision, target));
    }

    public void playMirror(int handIndex, int x, int y, Direction direction, long revision) {
        input.execute(new CastResponseInput(handIndex, x, y, direction, revision));
    }
}
