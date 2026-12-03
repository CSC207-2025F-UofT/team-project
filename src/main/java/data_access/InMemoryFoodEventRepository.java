package data_access;

import entity.FoodEvent;
import entity.Report;

import use_case.create_food.CreateFoodDataAccessInterface;
import use_case.browse_food.FoodEventRepository;
import use_case.report_food_event.ReportFoodEventDataAccessInterface;
import use_case.expire_food_event.ExpireFoodEventDataAccessInterface;

import java.util.ArrayList;
import java.util.List;

public class InMemoryFoodEventRepository implements
        CreateFoodDataAccessInterface,
        FoodEventRepository,
        ReportFoodEventDataAccessInterface,
        ExpireFoodEventDataAccessInterface {

    private final List<FoodEvent> foodEvents = new ArrayList<>();
    private final List<Report> reports = new ArrayList<>();

    @Override
    public void save(FoodEvent event) {
        foodEvents.add(event);
    }

    @Override
    public List<FoodEvent> getAllEvents() {
        return new ArrayList<>(foodEvents);
    }

    @Override
    public FoodEvent getFoodEventById(String eventId) {
        for (FoodEvent event : foodEvents) {
            if (event.getEventId().equals(eventId)) {
                return event;
            }
        }
        return null;
    }

    @Override
    public void saveReport(Report report) {
        reports.add(report);
    }
    @Override
    public List<FoodEvent> getAllActiveEvents() {
        return new ArrayList<>(foodEvents);
    }

    @Override
    public void removeFromActiveListings(String eventId) {
        foodEvents.removeIf(event -> event.getEventId().equals(eventId));
    }

}