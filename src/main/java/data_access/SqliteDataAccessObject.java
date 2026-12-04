package data_access;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import use_case.PhotoAccessException;
import use_case.PhotoAccessInterface;
import use_case.TripAccessException;
import use_case.TripAccessInterface;

import entity.ImageType;
import entity.Location;
import entity.LocationInfo;
import entity.Photo;
import entity.Trip;

/** SQLite-based storage for trips & photos. Opens a fresh connection per call. */
public class SqliteDataAccessObject implements TripAccessInterface, PhotoAccessInterface {
    private static final String FILE_NAME = "data.db";
    private static final String URL_PREFIX = "jdbc:sqlite:";

    // schema
    private static final String[] SCHEMA = {"""
        CREATE TABLE IF NOT EXISTS photos (
            id         TEXT PRIMARY KEY,
            image_type TEXT,
            time       TEXT,
            lat        REAL,
            lon        REAL,
            city       TEXT,
            county     TEXT,
            state      TEXT,
            country    TEXT,
            continent  TEXT,
            landmark   TEXT
        )""", """
        CREATE TABLE IF NOT EXISTS trips (
            id         TEXT PRIMARY KEY,
            name       TEXT NOT NULL,
            start_time TEXT,
            end_time   TEXT
        )""", """
        CREATE TABLE IF NOT EXISTS trip_photos(
            trip_id  TEXT    NOT NULL REFERENCES trips(id) ON DELETE CASCADE,
            photo_id TEXT    NOT NULL REFERENCES photos(id),
            position INTEGER NOT NULL,
            PRIMARY KEY (trip_id, position)
        )""",
        "CREATE INDEX IF NOT EXISTS idx_trip_photos_trip ON trip_photos(trip_id)"
    };

    // SQL
    private static final String SELECT_PHOTO = "SELECT * FROM photos WHERE id = ?";
    private static final String SELECT_ALL_PHOTOS = "SELECT * FROM photos ORDER BY rowid";
    private static final String SELECT_PHOTOS_BY_TRIP = """
        SELECT p.* FROM trip_photos tp
        JOIN photos p ON p.id = tp.photo_id
        WHERE tp.trip_id = ?
        ORDER BY tp.position
        """;
    private static final String UPSERT_PHOTO = """
        INSERT INTO photos (id, image_type, time, lat, lon, city, county, state, country, continent, landmark)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        ON CONFLICT(id) DO UPDATE SET
            image_type = excluded.image_type,
            time       = excluded.time,
            lat        = excluded.lat,
            lon        = excluded.lon,
            city       = excluded.city,
            county     = excluded.county,
            state      = excluded.state,
            country    = excluded.country,
            continent  = excluded.continent,
            landmark   = excluded.landmark
        """;
    private static final String SELECT_TRIP = "SELECT * FROM trips WHERE id = ?";
    private static final String SELECT_ALL_TRIPS = "SELECT * FROM trips ORDER BY rowid";
    private static final String SELECT_TRIP_PHOTO_IDS =
        "SELECT photo_id FROM trip_photos WHERE trip_id = ? ORDER BY position";
    private static final String SELECT_ALL_TRIP_PHOTO_IDS =
        "SELECT trip_id, photo_id FROM trip_photos ORDER BY trip_id, position";
    private static final String UPSERT_TRIP = """
        INSERT INTO trips (id, name, start_time, end_time) VALUES (?, ?, ?, ?)
        ON CONFLICT(id) DO UPDATE SET
            name       = excluded.name,
            start_time = excluded.start_time,
            end_time   = excluded.end_time
        """;
    private static final String CLEAR_TRIP_PHOTOS = "DELETE FROM trip_photos WHERE trip_id = ?";
    private static final String INSERT_TRIP_PHOTO =
        "INSERT INTO trip_photos (trip_id, photo_id, position) VALUES (?, ?, ?)";
    private static final String DELETE_TRIP = "DELETE FROM trips WHERE id = ?";

    // time formatting
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final StorageResolver resolver;

    private String lastUrl;

    public SqliteDataAccessObject(StorageResolver resolver) {
        Path path = resolver.getDirectory().resolve(FILE_NAME);

        this.resolver = resolver;
        this.lastUrl = null;

        try (Connection conn = connect(); Statement st = conn.createStatement()) {
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Could not initialize database at " + path, e);
        }
    }

    public Connection connect() throws SQLException, IOException {
        Path path = resolver.getDirectory().resolve(FILE_NAME);
        String url = URL_PREFIX + path;
        boolean initialConn = lastUrl == null || !url.equals(lastUrl);

        if (initialConn) {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
        }

        Connection conn = DriverManager.getConnection(url);

        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.execute("PRAGMA busy_timeout = 5000");

            if (initialConn) {
                // WAL so reader's can keep reading during writes.
                st.execute("PRAGMA journal_mode = WAL");
                for (String sql : SCHEMA) {
                    st.execute(sql);
                }
            }

        } catch (SQLException e) {
            conn.close();
            throw e;
        }

        lastUrl = url;

        return conn;
    }

    // private Connection connect() throws SQLException {
    //     Connection conn = DriverManager.getConnection(url);
    //     try (Statement st = conn.createStatement()) {
    //         st.execute("PRAGMA foreign_keys = ON");
    //         st.execute("PRAGMA busy_timeout = 5000");
    //     } catch (SQLException e) {
    //         conn.close();
    //         throw e;
    //     }
    //     return conn;
    // }

    // Photos
    @Override
    public Photo getPhotoById(String id) {
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(SELECT_PHOTO)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapPhoto(rs) : null;
            }
        } catch (SQLException | IOException e) {
            throw new PhotoAccessException("Photo read failed", e);
        }
    }

    @Override
    public List<Photo> getPhotos() {
        try (Connection conn = connect();
            PreparedStatement ps = conn.prepareStatement(SELECT_ALL_PHOTOS);
            ResultSet rs = ps.executeQuery()) {
            List<Photo> result = new ArrayList<>();
            while (rs.next()) {
                result.add(mapPhoto(rs));
            }
            return result;
        } catch (SQLException | IOException e) {
            throw new PhotoAccessException("Photo read failed", e);
        }
    }

    @Override
    public List<Photo> getPhotosByTripId(String tripId) {
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(SELECT_PHOTOS_BY_TRIP)) {
            ps.setString(1, tripId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Photo> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(mapPhoto(rs));
                }
                return result;
            }
        } catch (SQLException | IOException e) {
            throw new PhotoAccessException("Photo read failed", e);
        }
    }

    @Override
    public void writePhoto(Photo photo) {
        writePhotos(List.of(photo));
    }

    @Override
    public void writePhotos(List<Photo> photos) {
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(UPSERT_PHOTO)) {
                for (Photo photo : photos) {
                    bindPhoto(ps, photo);
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException | IOException e) {
            throw new PhotoAccessException("Photo write failed", e);
        }
    }

    // Trips
    @Override
    public Trip getTripById(String id) {
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(SELECT_TRIP)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return mapTrip(rs, loadPhotoIds(conn, id));
            }
        } catch (SQLException | IOException e) {
            throw new TripAccessException("Trip read failed", e);
        }
    }

    @Override
    public List<Trip> getTrips() {
        try (Connection conn = connect()) {
            Map<String, List<String>> photoIdsByTrip = new HashMap<>();
            try (PreparedStatement ps = conn.prepareStatement(SELECT_ALL_TRIP_PHOTO_IDS);
                ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    photoIdsByTrip.computeIfAbsent(rs.getString("trip_id"), k -> new ArrayList<>())
                        .add(rs.getString("photo_id"));
                }
            }
            List<Trip> result = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(SELECT_ALL_TRIPS); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString("id");
                    result.add(mapTrip(rs, photoIdsByTrip.getOrDefault(id, List.of())));
                }
            }
            return result;
        } catch (SQLException | IOException e) {
            throw new TripAccessException("Trip read failed", e);
        }
    }

    @Override
    public void writeTrip(Trip trip) {
        writeTrips(List.of(trip));
    }

    @Override
    public void writeTrips(List<Trip> trips) {
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement upsert = conn.prepareStatement(UPSERT_TRIP);
                PreparedStatement clear = conn.prepareStatement(CLEAR_TRIP_PHOTOS);
                PreparedStatement link = conn.prepareStatement(INSERT_TRIP_PHOTO)) {

                for (Trip trip : trips) {
                    upsert.setString(1, trip.getId());
                    upsert.setString(2, trip.getName());
                    upsert.setString(3, formatTime(trip.getStartTime()));
                    upsert.setString(4, formatTime(trip.getEndTime()));
                    upsert.executeUpdate();

                    clear.setString(1, trip.getId());
                    clear.executeUpdate();

                    List<String> photoIds = trip.getPhotoIds();
                    for (int i = 0; i < photoIds.size(); i++) {
                        link.setString(1, trip.getId());
                        link.setString(2, photoIds.get(i));
                        link.setInt(3, i);
                        link.addBatch();
                    }
                    link.executeBatch();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException | IOException e) {
            throw new TripAccessException("Trip write failed", e);
        }
    }

    @Override
    public void deleteTripById(String id) {
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(DELETE_TRIP)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException | IOException e) {
            throw new TripAccessException("Trip write failed", e);
        }
    }

    // mapping
    private static void bindPhoto(PreparedStatement ps, Photo photo) throws SQLException {
        Location location = photo.getLocation();
        LocationInfo info = location == null ? null : location.getInfo();

        ps.setString(1, photo.getId());
        ps.setString(2, photo.getType() == null ? null : photo.getType().name());
        ps.setString(3, formatTime(photo.getTime()));
        ps.setObject(4, location == null ? null : location.getLatitude(), Types.REAL);
        ps.setObject(5, location == null ? null : location.getLongitude(), Types.REAL);
        ps.setString(6, info == null ? null : info.getCity());
        ps.setString(7, info == null ? null : info.getCounty());
        ps.setString(8, info == null ? null : info.getState());
        ps.setString(9, info == null ? null : info.getCountry());
        ps.setString(10, info == null ? null : info.getContinent());
        ps.setString(11, info == null ? null : info.getLandmark());
    }

    private static Photo mapPhoto(ResultSet rs) throws SQLException {
        String typeName = rs.getString("image_type");
        ImageType type = typeName == null ? null : ImageType.valueOf(typeName);
        LocalDateTime time = parseTime(rs.getString("time"));

        Location location = null;
        double lat = rs.getDouble("lat");
        if (!rs.wasNull()) {
            double lon = rs.getDouble("lon");
            location = new Location(lat, lon, mapLocationInfo(rs));
        }
        return new Photo(rs.getString("id"), type, location, time);
    }

    private static LocationInfo mapLocationInfo(ResultSet rs) throws SQLException {
        String city = rs.getString("city");
        String county = rs.getString("county");
        String state = rs.getString("state");
        String country = rs.getString("country");
        String continent = rs.getString("continent");
        String landmark = rs.getString("landmark");

        boolean allNull = city == null && county == null && state == null && country == null && continent == null
            && landmark == null;

        return allNull ? null : new LocationInfo(city, county, state, country, continent, landmark);
    }

    private static Trip mapTrip(ResultSet rs, List<String> photoIds) throws SQLException {
        return new Trip(rs.getString("id"), rs.getString("name"), parseTime(rs.getString("start_time")),
            parseTime(rs.getString("end_time")), photoIds);
    }

    private static List<String> loadPhotoIds(Connection conn, String tripId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SELECT_TRIP_PHOTO_IDS)) {
            ps.setString(1, tripId);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> ids = new ArrayList<>();
                while (rs.next()) {
                    ids.add(rs.getString("photo_id"));
                }
                return ids;
            }
        }
    }

    private static String formatTime(LocalDateTime time) {
        return time == null ? null : TIME_FORMAT.format(time);
    }

    private static LocalDateTime parseTime(String text) {
        return text == null ? null : LocalDateTime.parse(text, TIME_FORMAT);
    }
}
