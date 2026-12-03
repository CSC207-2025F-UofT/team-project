package use_case.add_productivity;

public interface AddProductivityInputBoundary {
    void execute(AddProductivityInputData addProductivityInputData);
    void switchToHomeScreen();
}
