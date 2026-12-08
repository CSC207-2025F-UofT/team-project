package interface_adapter.application_form;

import interface_adapter.ViewModel;

public class ApplicationFormViewModel extends ViewModel<ApplicationFormState> {

    public ApplicationFormViewModel() {
        super("application form");
        setState(new ApplicationFormState());
    }
}
