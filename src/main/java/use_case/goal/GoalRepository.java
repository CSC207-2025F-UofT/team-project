package use_case.goal;

import entity.Goal;

import java.util.List;

public interface GoalRepository {
    void save(Goal goal);

    Goal findById(String id);

    List<Goal> findAll();

    void deleteById(String id);
}
