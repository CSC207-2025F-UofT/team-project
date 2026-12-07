package app;

import java.util.Objects;
import java.util.concurrent.Executor;

/** Groups the executors used by the desktop application. */
public final class ApplicationExecutors {

  private final Executor localWorker;
  private final Executor searchWorker;
  private final Executor recommendationWorker;
  private final Executor ui;

  /** Creates the executor configuration. */
  public ApplicationExecutors(
      Executor localWorker,
      Executor searchWorker,
      Executor recommendationWorker,
      Executor ui) {

    this.localWorker = Objects.requireNonNull(localWorker);
    this.searchWorker = Objects.requireNonNull(searchWorker);
    this.recommendationWorker =
        Objects.requireNonNull(recommendationWorker);
    this.ui = Objects.requireNonNull(ui);
  }

  /** Uses a shared background executor, primarily for deterministic tests. */
  public static ApplicationExecutors shared(
      Executor worker, Executor ui) {

    return new ApplicationExecutors(worker, worker, worker, ui);
  }

  public Executor getLocalWorker() {
    return localWorker;
  }

  public Executor getSearchWorker() {
    return searchWorker;
  }

  public Executor getRecommendationWorker() {
    return recommendationWorker;
  }

  public Executor getUi() {
    return ui;
  }
}