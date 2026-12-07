// use_case/use_case3_scheduler/SchedulerOutputBoundary.java
package usecase.scheduler;

public interface SchedulerOutputBoundary {
  void prepareSuccessView(SchedulerOutputData output);

  void prepareFailView(String errorMessage);
}
