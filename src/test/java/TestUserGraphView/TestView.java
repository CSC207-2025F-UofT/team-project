package TestUserGraphView;

import ViewManager.ViewManagerModel;
import data_access.SupabaseCognitiveDataAccessObject;
import interface_adapter.Loggedin.LoggedinViewModel;
import interface_adapter.view_graph.ViewGraphController;
import interface_adapter.view_graph.ViewGraphPresenter;
import interface_adapter.view_graph.ViewGraphViewModel;
import use_case.view_graph.*;
import view.UserViewGraphView;
import use_case.viewGraph.fauxDB;


import javax.swing.*;
import use_case.get_data.get_dataDataAccessInterface;

public class TestView {
    // for testing & temporary viewing of view
    public static void main(String[] args) {
        // faux app builder
        get_dataDataAccessInterface dBAccess = new SupabaseCognitiveDataAccessObject();
        ViewManagerModel VMM = new ViewManagerModel();
        ViewGraphViewModel ViewGraphVM = new ViewGraphViewModel();
        LoggedinViewModel loggedinViewModel = new LoggedinViewModel();

        ViewGraphOutputBoundry presenter = new ViewGraphPresenter(VMM, ViewGraphVM, loggedinViewModel);
        ViewGraphInputBoundry interactor = new ViewGraphInteractor(dBAccess, presenter);
        UserViewGraphView u = new UserViewGraphView(ViewGraphVM, new ViewGraphController(interactor),
                loggedinViewModel);

        ViewGraphVM.addListener(u);

        JFrame frame = new JFrame();
        frame.setSize(400, 400);
        frame.setContentPane(u);
        frame.setVisible(true);

        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }
}
