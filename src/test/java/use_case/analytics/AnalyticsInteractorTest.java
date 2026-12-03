package use_case.analytics;

import data_access.InMemoryDataAccessObject;
import entity.*;
import org.junit.jupiter.api.*;
import use_case.PhotoAccessException;
import use_case.TripAccessException;
import use_case.dashboard.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test analytics use case generate the correct outputs and invoke failure view in either scenario.
 */
class AnalyticsInteractorTest {

    private CapturingPresenter presenter;
    private InMemoryDataAccessObject dataAccess;
    private InMemoryDataAccessObject failureDataAccess;

    private static class CapturingPresenter implements DashboardOutputBoundary {
        DashboardOutputData dashboardOutputData;
        String errorMessage;
        @Override
        public void prepareSuccessView(DashboardOutputData dashboardOutputData) {
            this.dashboardOutputData = dashboardOutputData;
        }

        @Override
        public void prepareFailureView(String msg) {
            this.errorMessage = msg;
        }
    }

    @BeforeEach
    void setUp() {
        presenter = new CapturingPresenter();
        dataAccess = new InMemoryDataAccessObject();
        failureDataAccess = new InMemoryDataAccessObject() {
            @Override
            public List<Trip> getTrips() {
                throw new TripAccessException("Load trips failed.");
            }
            @Override
            public List<Photo> getPhotos() {
                throw new PhotoAccessException("Load photos failed.");
            }
        };
    }

    @AfterEach
    void tearDown() {
        dataAccess = null;
        failureDataAccess = null;
        presenter = null;
    }

    @Nested
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class MostVisitedCitySuccessTests {
        // static to ensure its value is preserved
        private static List<DashboardOutputDataCatalog.Visit> visits;

        @BeforeEach
        void setUp() {
            dataAccess.writePhotos(List.of(
                    new Photo("a1", ImageType.JPEG, new Location(
                            1, 1, new LocationInfo(
                            "cityA", "countyA", "stateA", "countryA", "continentA", "landmarkA")),
                            LocalDateTime.of(2026, 10, 5, 2, 1)
                    ),
                    new Photo("a2", ImageType.JPEG, new Location(
                            1, 1, new LocationInfo(
                            "cityA", "countyA", "stateA", "countryA", "continentA", "landmarkB")),
                            LocalDateTime.of(2026, 11, 5, 2, 1)
                    ),
                    new Photo("b1", ImageType.JPEG, new Location(
                            2, 2, new LocationInfo(
                            "cityB", "countyA", "stateA", "countryA", "continentA", "landmarkC")),
                            LocalDateTime.of(2026, 11, 5, 2, 1)
                    )
            ));
            dataAccess.writeTrips(List.of(
                    new Trip("1", "to-city-A", LocalDateTime.of(2026, 10, 2, 1, 1), LocalDateTime.of(2026, 10, 7, 2, 1)),
                    new Trip("2", "to-city-A-B", LocalDateTime.of(2026, 11, 2, 1, 1), LocalDateTime.of(2026, 10, 7, 2, 1))
            ));
            dataAccess.getTripById("1").addPhoto(dataAccess.getPhotoById("a1"));
            dataAccess.getTripById("2").addPhoto(dataAccess.getPhotoById("a2"));
            dataAccess.getTripById("2").addPhoto(dataAccess.getPhotoById("b1"));

            AnalyticsInteractor useCase = new AnalyticsInteractor(dataAccess, dataAccess, presenter);
            DashboardInputDataCatalog.MostVisitedInputData inputData = new DashboardInputDataCatalog.MostVisitedInputData(
                    Optional.of(LocationInfoType.CITY)
            );
            useCase.execute(inputData);
        }

        /**
         * Test output data is not null, has one dashboard item for this type of analytics,
         * has type city, and has 2 city visits.
         */
        @Test
        @Order(1)
        void correctOutputDataFormat() {
            DashboardOutputData outputData = presenter.dashboardOutputData;
            assertNotNull(outputData);

            List<DashboardItem> items = outputData.getDashboardItems();
            assertEquals(1, items.size());

            DashboardOutputDataCatalog.MostVisited item = (DashboardOutputDataCatalog.MostVisited) items.getFirst();
            assertInstanceOf(DashboardOutputDataCatalog.MostVisited.class, item);

            assertEquals(LocationInfoType.CITY, item.typeOfPlace());
            visits = item.placeVisits();
            assertEquals(2, visits.size());
        }

        /**
         * Test the output data is correct in type, content, and the inner ranking. City A appears
         * in both trips while City B only once, so City A should appear in the first item
         * in item.visits.
         */
        @Test
        @Order(2)
        void correctOrder() {
            DashboardOutputDataCatalog.Visit visit = visits.getFirst();
            assertInstanceOf(DashboardOutputDataCatalog.Visit.class, visit);
            assertEquals("cityA", visit.place());
            visit = visits.getLast();
            assertInstanceOf(DashboardOutputDataCatalog.Visit.class, visit);
            assertEquals("cityB", visit.place());
        }

        /**
         * Test city A visits contain correct values.
         */
        @Test
        @Order(2)
        void mostVisitedCityCorrectTableValuesForCityA() {
            DashboardOutputDataCatalog.Visit visit = visits.getFirst();
            assertInstanceOf(DashboardOutputDataCatalog.Visit.class, visit);
            assertEquals(2, visit.numberOfTimesVisited());
            assertEquals(
                    Set.of(LocalDate.of(2026, 10, 2), LocalDate.of(2026, 11, 2)),
                    Set.copyOf(visit.dates())
            );
            assertEquals(Set.of("landmarkA", "landmarkB"), Set.copyOf(visit.landmarks()));
        }

        /**
         * Test city B visits contain correct values.
         */
        @Test
        @Order(2)
        void mostVisitedCityCorrectTableValuesForCityB() {
            DashboardOutputDataCatalog.Visit visit = visits.getLast();
            assertInstanceOf(DashboardOutputDataCatalog.Visit.class, visit);
            assertEquals(1, visit.numberOfTimesVisited());
            assertEquals(
                    Set.of(LocalDate.of(2026, 11, 2)),
                    Set.copyOf(visit.dates())
            );
            assertEquals(Set.of("landmarkC"), Set.copyOf(visit.landmarks()));
        }
    }

    @Nested
    class MostVisitedCityFailureTests {
        @Test
        void accessFailureAndInvokedFailureView() {
            AnalyticsInteractor useCase = new AnalyticsInteractor(failureDataAccess, failureDataAccess, presenter);
            DashboardInputDataCatalog.MostVisitedInputData inputData = new DashboardInputDataCatalog.MostVisitedInputData(
                    Optional.of(LocationInfoType.CITY)
            );
            useCase.execute(inputData);
            assertNull(presenter.dashboardOutputData);
            assertNotNull(presenter.errorMessage);
        }

        @Test
        void noPhotosInvokedFailureView() {
            dataAccess.writeTrips(List.of(
                    new Trip("1", "to-city-A", LocalDateTime.of(2026, 10, 1, 1, 1), LocalDateTime.of(2026, 10, 7, 2, 1)),
                    new Trip("2", "to-city-A-B", LocalDateTime.of(2026, 11, 1, 1, 1), LocalDateTime.of(2026, 10, 7, 2, 1))
            ));
            AnalyticsInteractor useCase = new AnalyticsInteractor(dataAccess, dataAccess, presenter);
            DashboardInputDataCatalog.MostVisitedInputData inputData = new DashboardInputDataCatalog.MostVisitedInputData(
                    Optional.of(LocationInfoType.CITY)
            );

            useCase.execute(inputData);
            assertNull(presenter.dashboardOutputData);
            assertNotNull(presenter.errorMessage);
        }

        @Test
        void noTripsFailureView() {
            dataAccess.writePhotos(List.of(
                    new Photo("a1", ImageType.JPEG, new Location(
                            1, 1, new LocationInfo(
                            "cityA", "countyA", "stateA", "countryA", "continentA", "landmarkA")),
                            LocalDateTime.of(2026, 10, 5, 2, 1)
                    ),
                    new Photo("a2", ImageType.JPEG, new Location(
                            1, 1, new LocationInfo(
                            "cityA", "countyA", "stateA", "countryA", "continentA", "landmarkA")),
                            LocalDateTime.of(2026, 11, 5, 2, 1)
                    ),
                    new Photo("b1", ImageType.JPEG, new Location(
                            2, 2, new LocationInfo(
                            "cityB", "countyA", "stateA", "countryA", "continentA", "landmarkA")),
                            LocalDateTime.of(2026, 11, 5, 2, 1)
                    )
            ));

            AnalyticsInteractor useCase = new AnalyticsInteractor(dataAccess, dataAccess, presenter);
            DashboardInputDataCatalog.MostVisitedInputData inputData = new DashboardInputDataCatalog.MostVisitedInputData(
                    Optional.of(LocationInfoType.CITY)
            );

            useCase.execute(inputData);
            assertNull(presenter.dashboardOutputData);
            assertNotNull(presenter.errorMessage);
        }
    }

    @Nested
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class PhotoActivitySuccessTests {
        private static Map<LocalDateTime, Integer> dateToCount;

        @BeforeEach
        void setUp() {
            dataAccess.writePhotos(List.of(
                    new Photo("1", ImageType.JPEG, new Location(
                            1, 1, new LocationInfo(
                            "cityA", "countyA", "stateA", "countryA", "continentA", "landmarkA")),
                            LocalDateTime.of(2026, 10, 5, 2, 1)
                    ),
                    new Photo("2", ImageType.JPEG, new Location(
                            1, 1, new LocationInfo(
                            "cityA", "countyA", "stateA", "countryA", "continentA", "landmarkA")),
                            LocalDateTime.of(2026, 11, 5, 2, 1)
                    ),
                    new Photo("3", ImageType.JPEG, new Location(
                            1, 1, new LocationInfo(
                            "cityA", "countyA", "stateA", "countryA", "continentA", "landmarkA")),
                            LocalDateTime.of(2026, 11, 5, 2, 1)
                    )
            ));
            dataAccess.writeTrips(List.of(
                    new Trip("1", "trip1", LocalDateTime.of(2026, 10, 1, 1, 1), LocalDateTime.of(2026, 10, 7, 2, 1)),
                    new Trip("2", "trip2", LocalDateTime.of(2026, 11, 1, 1, 1), LocalDateTime.of(2026, 10, 7, 2, 1))
            ));
            dataAccess.getTripById("1").addPhoto(dataAccess.getPhotoById("1"));
            dataAccess.getTripById("1").addPhoto(dataAccess.getPhotoById("2"));
            dataAccess.getTripById("2").addPhoto(dataAccess.getPhotoById("3"));

            AnalyticsInteractor useCase = new AnalyticsInteractor(dataAccess, dataAccess, presenter);
            DashboardInputDataCatalog.PhotoActivityInputData inputData = new DashboardInputDataCatalog.PhotoActivityInputData(
                    Optional.of(AnalyticsOptions.TimeGrouping.MONTH)
            );
            useCase.execute(inputData);
        }
        @Test
        @Order(1)
        void correctOutputDataFormat() {
            DashboardOutputData outputData = presenter.dashboardOutputData;
            assertNotNull(outputData);

            List<DashboardItem> items = outputData.getDashboardItems();
            assertEquals(1, items.size());

            DashboardOutputDataCatalog.PhotoActivity item = (DashboardOutputDataCatalog.PhotoActivity) items.getFirst();
            assertInstanceOf(DashboardOutputDataCatalog.PhotoActivity.class, item);

            assertEquals(AnalyticsOptions.TimeGrouping.MONTH, item.grouping());
            dateToCount = item.dateToCount();
        }

        /**
         * Dates should be smoothened to month in this case.
         */
        @Test
        @Order(2)
        void correctDates() {
            assertEquals(2, dateToCount.size());
            assertEquals(
                    Set.of(LocalDateTime.of(2026, 10, 1, 0, 0), LocalDateTime.of(2026, 11, 1, 0, 0)),
                    dateToCount.keySet()
            );
        }

        @Test
        @Order(3)
        void correctCounts() {
            assertEquals(2, dateToCount.get(LocalDateTime.of(2026, 11, 1, 0, 0)));
            assertEquals(1, dateToCount.get(LocalDateTime.of(2026, 10, 1, 0, 0)));
        }
    }

    @Nested
    class PhotoActivityFailureTests {
        @Test
        void accessFailureAndInvokedFailureView() {

            dataAccess.writePhotos(List.of(
                    new Photo("1", ImageType.JPEG, new Location(
                            1, 1, new LocationInfo(
                            "cityA", "countyA", "stateA", "countryA", "continentA", "landmarkA")),
                            LocalDateTime.of(2026, 10, 5, 2, 1)
                    ),
                    new Photo("2", ImageType.JPEG, new Location(
                            1, 1, new LocationInfo(
                            "cityA", "countyA", "stateA", "countryA", "continentA", "landmarkA")),
                            LocalDateTime.of(2026, 11, 5, 2, 1)
                    ),
                    new Photo("3", ImageType.JPEG, new Location(
                            1, 1, new LocationInfo(
                            "cityA", "countyA", "stateA", "countryA", "continentA", "landmarkA")),
                            LocalDateTime.of(2026, 11, 5, 2, 1)
                    )
            ));
            dataAccess.writeTrips(List.of(
                    new Trip("1", "trip1", LocalDateTime.of(2026, 10, 1, 1, 1), LocalDateTime.of(2026, 10, 7, 2, 1)),
                    new Trip("2", "trip2", LocalDateTime.of(2026, 11, 1, 1, 1), LocalDateTime.of(2026, 10, 7, 2, 1))
            ));
            dataAccess.getTripById("1").addPhoto(dataAccess.getPhotoById("1"));
            dataAccess.getTripById("1").addPhoto(dataAccess.getPhotoById("2"));
            dataAccess.getTripById("2").addPhoto(dataAccess.getPhotoById("3"));

            AnalyticsInteractor useCase = new AnalyticsInteractor(failureDataAccess, failureDataAccess, presenter);
            DashboardInputDataCatalog.PhotoActivityInputData inputData = new DashboardInputDataCatalog.PhotoActivityInputData(
                    Optional.of(AnalyticsOptions.TimeGrouping.MONTH)
            );

            useCase.execute(inputData);
            assertNull(presenter.dashboardOutputData);
            assertNotNull(presenter.errorMessage);
        }

        @Test
        void noPhotosInvokedFailureView() {
            dataAccess.writeTrips(List.of(
                    new Trip("1", "1", LocalDateTime.of(2026, 10, 1, 1, 1), LocalDateTime.of(2026, 10, 7, 2, 1)),
                    new Trip("2", "2", LocalDateTime.of(2026, 11, 1, 1, 1), LocalDateTime.of(2026, 10, 7, 2, 1))
            ));

            AnalyticsInteractor useCase = new AnalyticsInteractor(dataAccess, dataAccess, presenter);
            DashboardInputDataCatalog.PhotoActivityInputData inputData = new DashboardInputDataCatalog.PhotoActivityInputData(
                    Optional.of(AnalyticsOptions.TimeGrouping.MONTH)
            );

            useCase.execute(inputData);
            assertNull(presenter.dashboardOutputData);
            assertNotNull(presenter.errorMessage);
        }
    }
}
