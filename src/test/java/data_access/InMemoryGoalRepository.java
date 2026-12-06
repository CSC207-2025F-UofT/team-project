package data_access;

import entity.Goal;
import use_case.goal.GoalRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InMemoryGoalRepository implements GoalRepository {
    private final Map<String, Goal> goals = new HashMap<>();

    @Override
    public void save(Goal goal) {
        goals.put(goal.getId(), goal);
    }

    @Override
    public Goal findById(String id) {
        return goals.get(id);
    }

    @Override
    public List<Goal> findAll() {
        return new ArrayList<>(goals.values());
    }

    @Override
    public void deleteById(String id) {
        goals.remove(id);
    }
}
