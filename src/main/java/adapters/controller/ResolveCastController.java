package adapters.controller;

import usecase.resolvecast.ResolveCastInput;
import usecase.resolvecast.ResolveCastInputBoundary;

public final class ResolveCastController {
    private final ResolveCastInputBoundary input;

    public ResolveCastController(ResolveCastInputBoundary input) {
        this.input = input;
    }

    public void pass(long revision) {
        input.execute(new ResolveCastInput(revision));
    }
}
