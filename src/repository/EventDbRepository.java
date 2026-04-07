package repository;

import domain.event.Event;
import domain.event.RaceEvent;
import domain.user.Duck;
import domain.user.ObserverUser;
import domain.user.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventDbRepository implements PagingRepository<Long, Event> {
    private UserDbRepository userRepo;

    public EventDbRepository(UserDbRepository userRepo) {
        this.userRepo = userRepo;
    }

    public Long getNextId() {
        String sql = "SELECT MAX(id) AS max_id FROM events";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong("max_id") + 1;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 1L;
    }

    private Connection getConnection() {
        return DbConnection.getConnection();
    }

    @Override
    public Page<Event> findAll(Pageable pageable) {
        List<Event> events = new ArrayList<>();
        int limit = pageable.getPageSize();
        int offset = pageable.getPageNumber() * pageable.getPageSize();

        // Join-ul ramane necesar pentru a construi obiectele corect
        String sql = "SELECT e.*, r.number_of_lanes FROM events e " +
                "LEFT JOIN race_events r ON e.id = r.id " +
                "LIMIT ? OFFSET ?";

        String countSql = "SELECT count(*) AS count FROM events";
        int totalCount = 0;

        try (PreparedStatement psCount = getConnection().prepareStatement(countSql);
             ResultSet rsCount = psCount.executeQuery()) {
            if(rsCount.next()) {
                totalCount = rsCount.getInt("count");
            }
        } catch (SQLException e) { e.printStackTrace(); }

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Event event = extractEventFromResultSet(rs);
                    loadSubscribers(event);
                    if (event instanceof RaceEvent) {
                        loadParticipants((RaceEvent) event);
                    }
                    events.add(event);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new Page<>(events, totalCount);
    }

    @Override
    public void addEntity(Event event) {
        String sqlEvent = "INSERT INTO events (id, name, description, event_type) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sqlEvent)) {
            ps.setLong(1, event.getId());
            ps.setString(2, event.getName());
            ps.setString(3, event.getDescription());

            if (event instanceof RaceEvent) {
                ps.setString(4, "RaceEvent");
                ps.executeUpdate();
                addRaceEventDetails((RaceEvent) event);
            } else {
                ps.setString(4, "Event");
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addRaceEventDetails(RaceEvent race) throws SQLException {
        String sql = "INSERT INTO race_events (id, number_of_lanes) VALUES (?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, race.getId());
            ps.setInt(2, race.getNumberOfLanes());
            ps.executeUpdate();

            for (Duck duck : race.getParticipants()) {
                addParticipant(race.getId(), duck.getId());
            }
        }
    }

    @Override
    public void removeEntityById(Long id) {
        String sql = "DELETE FROM events WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Event getEntityById(Long id) {
        String sql = "SELECT e.*, r.number_of_lanes FROM events e " +
                "LEFT JOIN race_events r ON e.id = r.id " +
                "WHERE e.id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Event event = extractEventFromResultSet(rs);
                loadSubscribers(event);
                if (event instanceof RaceEvent) {
                    loadParticipants((RaceEvent) event);
                }
                return event;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Event> getAllEntities() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT e.*, r.number_of_lanes FROM events e " +
                "LEFT JOIN race_events r ON e.id = r.id";
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Event event = extractEventFromResultSet(rs);
                loadSubscribers(event);
                if (event instanceof RaceEvent) {
                    loadParticipants((RaceEvent) event);
                }
                events.add(event);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return events;
    }

    public void addSubscriber(Long eventId, Long userId) {
        String sql = "INSERT INTO event_subscribers (event_id, user_id) VALUES (?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                System.out.println("Userul este deja abonat (Ignorat).");
            } else {
                e.printStackTrace();
            }
        }
    }

    public void removeSubscriber(Long eventId, Long userId) {
        String sql = "DELETE FROM event_subscribers WHERE event_id = ? AND user_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void addParticipant(Long raceId, Long duckId) {
        String sql = "INSERT INTO event_participants (event_id, duck_id) VALUES (?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, raceId);
            ps.setLong(2, duckId);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                System.out.println("Rata este deja inscrisa în cursa (Ignorat).");
            } else {
                e.printStackTrace();
            }
        }
    }

    private Event extractEventFromResultSet(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String name = rs.getString("name");
        String description = rs.getString("description");
        String type = rs.getString("event_type");

        if ("RaceEvent".equals(type)) {
            int lanes = rs.getInt("number_of_lanes");
            return new RaceEvent(id, name, description, lanes);
        } else {
            return new Event(id, name, description);
        }
    }

    private void loadSubscribers(Event event) {
        String sql = "SELECT user_id FROM event_subscribers WHERE event_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, event.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Long userId = rs.getLong("user_id");
                User user = userRepo.getEntityById(userId);
                if (user != null) {
                    // Refacem obiectul ObserverUser si il adaugam in lista din memorie
                    event.subscribe(new ObserverUser(user));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void register(Long userId, Long eventId) {
        addSubscriber(eventId, userId);
    }

    private void loadParticipants(RaceEvent race) {
        String sql = "SELECT duck_id FROM event_participants WHERE event_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, race.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Long duckId = rs.getLong("duck_id");
                User user = userRepo.getEntityById(duckId);
                if (user instanceof Duck) {
                    race.addParticipant((Duck) user);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}