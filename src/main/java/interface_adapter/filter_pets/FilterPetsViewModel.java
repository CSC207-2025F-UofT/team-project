package interface_adapter.filter_pets;

public class FilterPetsViewModel {
    private final String viewName;
    private FilterPetsState state = new FilterPetsState(); // has all data from current view state (pets, filtered values...)

    public FilterPetsViewModel(String viewName) {
        this.viewName = viewName;
    }

    public String getViewName() {
        return viewName;
    }

    public FilterPetsState getState() {
        return state;
    }

    public void setState(FilterPetsState state) {
        this.state = state;
    }
}