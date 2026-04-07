package repository;

import domain.flock.*;
import domain.user.Duck;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FlockDbRepository implements PagingRepository<Long, Flock<? extends Duck>> {
    private UserDbRepository userRepo;

    public FlockDbRepository(UserDbRepository userRepo) {
        this.userRepo = userRepo;
    }

    public Long getNextId() {
        String sql = "SELECT MAX(id) AS max_id FROM flocks";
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
    public Page<Flock<? extends Duck>> findAll(Pageable pageable) {
        List<Flock<? extends Duck>> flocks = new ArrayList<>();
        int limit = pageable.getPageSize();
        int offset = pageable.getPageNumber() * pageable.getPageSize();

        String sql = "SELECT * FROM flocks LIMIT ? OFFSET ?";
        String countSql = "SELECT count(*) AS count FROM flocks";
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
                    Flock<? extends Duck> flock = createFlockInstance(rs);
                    loadMembers(flock);
                    flocks.add(flock);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new Page<>(flocks, totalCount);
    }

    public void addMemberToFlock(Long flockId, Long duckId) {
        String sql = "INSERT INTO flock_members (flock_id, duck_id) VALUES (?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, flockId);
            ps.setLong(2, duckId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void addEntity(Flock<? extends Duck> flock) {
        String sqlFlock = "INSERT INTO flocks (id, name, type) VALUES (?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sqlFlock)) {
            ps.setLong(1, flock.getFlockId());
            ps.setString(2, flock.getFlockName());

            String type = "";
            if (flock instanceof SwimmingFlock) type = "SwimmingFlock";
            else if (flock instanceof FlyingFlock) type = "FlyingFlock";
            else if (flock instanceof FlyingAndSwimmingFlock) type = "FlyingAndSwimmingFlock";

            ps.setString(3, type);
            ps.executeUpdate();

            for (Duck d : flock.getMembers()) {
                addMemberToFlock(flock.getFlockId(), d.getId());
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void removeEntityById(Long id) {
        String sql = "DELETE FROM flocks WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Flock<? extends Duck> getEntityById(Long id) {
        String sql = "SELECT * FROM flocks WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Flock<? extends Duck> flock = createFlockInstance(rs);
                loadMembers(flock);
                return flock;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Flock<? extends Duck>> getAllEntities() {
        List<Flock<? extends Duck>> flocks = new ArrayList<>();
        String sql = "SELECT * FROM flocks";
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Flock<? extends Duck> flock = createFlockInstance(rs);
                loadMembers(flock);
                flocks.add(flock);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return flocks;
    }

    private Flock<? extends Duck> createFlockInstance(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String name = rs.getString("name");
        String type = rs.getString("type");

        switch (type) {
            case "SwimmingFlock": return new SwimmingFlock(id, name);
            case "FlyingFlock": return new FlyingFlock(id, name);
            case "FlyingAndSwimmingFlock": return new FlyingAndSwimmingFlock(id, name);
            default: throw new IllegalArgumentException("Unknown flock type: " + type);
        }
    }

    private void loadMembers(Flock flock) {
        String sql = "SELECT duck_id FROM flock_members WHERE flock_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, flock.getFlockId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Long duckId = rs.getLong("duck_id");
                Duck duck = (Duck) userRepo.getEntityById(duckId);
                if (duck != null) {
                    try {
                        flock.addMember(duck);
                    } catch (Exception e) {
                        System.out.println("Eroare la incarcarea membrului: " + e.getMessage());
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}