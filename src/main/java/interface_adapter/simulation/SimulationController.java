package interface_adapter.simulation;

import use_case.simulation.PlayInputBoundary;
import use_case.simulation.RewindInputBoundary;
import use_case.simulation.SetSpeedInputBoundary;
import use_case.simulation.StepInputBoundary;
import use_case.simulation.StopInputBoundary;

public final class SimulationController {
    private final PlayInputBoundary play;
    private final StepInputBoundary step;
    private final StopInputBoundary stop;
    private final SetSpeedInputBoundary speed;
    private final RewindInputBoundary rewind;

    public SimulationController(PlayInputBoundary play, StepInputBoundary step, StopInputBoundary stop,
                                SetSpeedInputBoundary speed, RewindInputBoundary rewind) {
        this.play = play;
        this.step = step;
        this.stop = stop;
        this.speed = speed;
        this.rewind = rewind;
    }

    public void play() {
        play.play();
    }

    public void step(double seconds) {
        step.step(seconds);
    }

    public void stop() {
        stop.stop();
    }

    public void setSpeed(double simSpeed) {
        speed.setSpeed(simSpeed);
    }

    public void rewind(int index) {
        rewind.rewind(index);
    }
}
