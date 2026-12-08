package app;

import java.awt.Dimension;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import entities.Course;
import frameworks_and_drivers.data_access.Database;
import frameworks_and_drivers.data_access.SqliteCalendarDataAccessAdapter;
import frameworks_and_drivers.data_access.SqliteCourseDataAccessObject;
import frameworks_and_drivers.data_access.SqliteEventDataAccessObject;
import frameworks_and_drivers.view.CalendarWorkspaceView;
import interface_adapters.calendar.CalendarController;
import interface_adapters.calendar.CalendarPresenter;
import interface_adapters.calendar.CalendarViewModel;
import use_cases.add_event.AddEventInteractor;
import use_cases.delete_event.DeleteEventInteractor;
import use_cases.edit_event.EditEventInteractor;
import use_cases.filter_events.FilterEventsInteractor;
import use_cases.load_calendar.LoadCalendarInteractor;

/** Builds and launches the SQLite-backed desktop application. */
public final class QuercusProApplication {
    private QuercusProApplication() { }

    /** Opens the calendar workspace and initializes its persistent data source. */
    public static void start() {
        try {
            final Database database = Database.atDefaultLocation();
            database.initSchema();
            final SqliteCourseDataAccessObject courseDao = new SqliteCourseDataAccessObject(database);
            final SqliteEventDataAccessObject eventDao = new SqliteEventDataAccessObject(database);
            seedDemoCourseWhenEmpty(courseDao);

            final SqliteCalendarDataAccessAdapter dataAccess =
                    new SqliteCalendarDataAccessAdapter(courseDao, eventDao);
            final CalendarViewModel viewModel = new CalendarViewModel();
            final CalendarPresenter presenter = new CalendarPresenter(viewModel);
            final LoadCalendarInteractor load = new LoadCalendarInteractor(dataAccess, presenter);
            final CalendarController controller = new CalendarController(
                    new AddEventInteractor(dataAccess, presenter),
                    new EditEventInteractor(dataAccess, presenter),
                    new DeleteEventInteractor(dataAccess, presenter),
                    load,
                    new FilterEventsInteractor(dataAccess, presenter));
            presenter.setReloadAction(controller::load);

            final JFrame frame = new JFrame("QuercusPro");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new CalendarWorkspaceView(viewModel, controller));
            frame.setMinimumSize(new Dimension(1200, 760));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        } catch (IOException | SQLException ex) {
            JOptionPane.showMessageDialog(null, "Could not start QuercusPro: " + ex.getMessage(),
                    "Startup error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void seedDemoCourseWhenEmpty(SqliteCourseDataAccessObject courseDao) throws SQLException {
        if (courseDao.findAll().isEmpty()) {
            courseDao.saveAll(List.of(new Course("demo-csc207", "CSC207H1",
                    "Software Design", "#3568A8")));
        }
    }
}
