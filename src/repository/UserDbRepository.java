package repository;

import domain.user.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDbRepository implements PagingRepository<Long, User> {

    public UserDbRepository() {
    }

   private Connection getConnection() {
        return DbConnection.getConnection();
    }

    public Long getNextId() {
        String sql = "SELECT MAX(id) AS max_id FROM users";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getLong("max_id") + 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 1L;
    }

    @Override
    public void addEntity(User user) {
        String sqlUser = "INSERT INTO users (id, username, email, password) VALUES (?, ?, ?, ?)";

        try (PreparedStatement psUser = getConnection().prepareStatement(sqlUser)) {
            psUser.setLong(1, user.getId());
            psUser.setString(2, user.getUsername());
            psUser.setString(3, user.getEmail());
            psUser.setString(4, user.getPassword());
            psUser.executeUpdate();

            if (user instanceof Person) {
                addPerson((Person) user);
            } else if (user instanceof Duck) {
                addDuck((Duck) user);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addPerson(Person person) throws SQLException {
        String sqlPerson = "INSERT INTO persons (id, first_name, last_name, birth_date, occupation, empathy_level) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sqlPerson)) {
            ps.setLong(1, person.getId());
            ps.setString(2, person.getFirstName());
            ps.setString(3, person.getLastName());
            ps.setString(4, person.getBirthDate());
            ps.setString(5, person.getOccupation());
            ps.setInt(6, person.getEmpathyLevel());
            ps.executeUpdate();
        }
    }

    private void addDuck(Duck duck) throws SQLException {
        String sqlDuck = "INSERT INTO ducks (id, type, speed, resistance) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sqlDuck)) {
            ps.setLong(1, duck.getId());
            ps.setString(2, duck.getType().toString()); // Enum -> String
            ps.setDouble(3, duck.getSpeed());
            ps.setDouble(4, duck.getResistance());
            ps.executeUpdate();
        }
    }

    @Override
    public void removeEntityById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public User getEntityById(Long id) {
        String sql = "SELECT u.*, p.first_name, p.last_name, p.birth_date, p.occupation, p.empathy_level, " +
                "d.type, d.speed, d.resistance " +
                "FROM users u " +
                "LEFT JOIN persons p ON u.id = p.id " +
                "LEFT JOIN ducks d ON u.id = d.id " +
                "WHERE u.id = ?";

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<User> getAllEntities() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT u.*, p.first_name, p.last_name, p.birth_date, p.occupation, p.empathy_level, " +
                "d.type, d.speed, d.resistance " +
                "FROM users u " +
                "LEFT JOIN persons p ON u.id = p.id " +
                "LEFT JOIN ducks d ON u.id = d.id";

        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    @Override
    public Page<User> findAll(Pageable pageable) {
        List<User> users = new ArrayList<>();

        int limit = pageable.getPageSize();
        int offset = pageable.getPageNumber() * pageable.getPageSize();

        String sql = "SELECT u.*, p.first_name, p.last_name, p.birth_date, p.occupation, p.empathy_level, " +
                "d.type, d.speed, d.resistance " +
                "FROM users u " +
                "LEFT JOIN persons p ON u.id = p.id " +
                "LEFT JOIN ducks d ON u.id = d.id " +
                "LIMIT ? OFFSET ?";

        String countSql = "SELECT count(*) AS count FROM users";

        int totalCount = 0;

        try (PreparedStatement psCount = getConnection().prepareStatement(countSql);
             ResultSet rsCount = psCount.executeQuery()) {
            if(rsCount.next()) {
                totalCount = rsCount.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(extractUserFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new Page<>(users, totalCount);
    }

    public Page<User> findAllFiltered(Pageable pageable, String userType) {
        List<User> users = new ArrayList<>();

        int limit = pageable.getPageSize();
        int offset = pageable.getPageNumber() * pageable.getPageSize();

        String whereClause = switch (userType) {
            case "PERSON" -> " WHERE p.id IS NOT NULL";
            case "DUCK" -> " WHERE d.id IS NOT NULL";
            default -> "";
        };

        String sql = "SELECT u.*, p.first_name, p.last_name, p.birth_date, p.occupation, p.empathy_level, " +
                "d.type, d.speed, d.resistance " +
                "FROM users u " +
                "LEFT JOIN persons p ON u.id = p.id " +
                "LEFT JOIN ducks d ON u.id = d.id " +
                whereClause +
                " LIMIT ? OFFSET ?";

        String countSql = "SELECT count(u.id) AS count FROM users u " +
                "LEFT JOIN persons p ON u.id = p.id " +
                "LEFT JOIN ducks d ON u.id = d.id " +
                whereClause;

        int totalCount = 0;

        try (PreparedStatement psCount = getConnection().prepareStatement(countSql);
             ResultSet rsCount = psCount.executeQuery()) {
            if(rsCount.next()) {
                totalCount = rsCount.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(extractUserFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new Page<>(users, totalCount);
    }

    public User getUserByUsername(String username) {
        String sql = "SELECT u.*, p.first_name, p.last_name, p.birth_date, p.occupation, p.empathy_level, " +
                "d.type, d.speed, d.resistance " +
                "FROM users u " +
                "LEFT JOIN persons p ON u.id = p.id " +
                "LEFT JOIN ducks d ON u.id = d.id " +
                "WHERE u.username = ?";

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String username = rs.getString("username");
        String email = rs.getString("email");
        String password = rs.getString("password");

        if (rs.getString("first_name") != null) {
            String firstName = rs.getString("first_name");
            String lastName = rs.getString("last_name");
            String birthDate = rs.getString("birth_date");
            String occupation = rs.getString("occupation");
            int empathyLevel = rs.getInt("empathy_level");

            return new Person(id, username, email, password, firstName, lastName, birthDate, occupation, empathyLevel);
        }
        else if (rs.getString("type") != null) {
            String typeStr = rs.getString("type");
            DuckType type = DuckType.valueOf(typeStr);
            double speed = rs.getDouble("speed");
            double resistance = rs.getDouble("resistance");

            switch (type) {
                case FLYING:
                    return new FlyingDuck(id, username, email, password, type, speed, resistance);
                case SWIMMING:
                    return new SwimmingDuck(id, username, email, password, type, speed, resistance);
                case FLYING_AND_SWIMMING:
                    return new FlyingAndSwimmingDuck(id, username, email, password, type, speed, resistance);
                default:
                    throw new IllegalArgumentException("Tip de rata necunoscut in baza de date: " + typeStr);
            }
        }

        throw new RuntimeException("User found without Person or Duck data (ID: " + id + ")");
    }
}