package repository;

import domain.friendship.Friendship;
import domain.user.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FriendshipDbRepository implements PagingRepository<Long, Friendship> {
    private UserDbRepository userRepo;

    public FriendshipDbRepository(UserDbRepository userRepo) {
        this.userRepo = userRepo;
    }

    public Long getNextId() {
        String sql = "SELECT MAX(id) AS max_id FROM friendships";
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
    public Page<Friendship> findAll(Pageable pageable) {
        List<Friendship> friendships = new ArrayList<>();
        int limit = pageable.getPageSize();
        int offset = pageable.getPageNumber() * pageable.getPageSize();

        String sql = "SELECT * FROM friendships LIMIT ? OFFSET ?";
        String countSql = "SELECT count(*) AS count FROM friendships";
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
                    Long id = rs.getLong("id");
                    Long u1Id = rs.getLong("user1_id");
                    Long u2Id = rs.getLong("user2_id");

                    User u1 = userRepo.getEntityById(u1Id);
                    User u2 = userRepo.getEntityById(u2Id);

                    if (u1 != null && u2 != null) {
                        friendships.add(new Friendship(id, u1, u2));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new Page<>(friendships, totalCount);
    }

    @Override
    public void addEntity(Friendship friendship) {
        String sql = "INSERT INTO friendships (id, user1_id, user2_id) VALUES (?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, friendship.getId());
            ps.setLong(2, friendship.getUser1().getId());
            ps.setLong(3, friendship.getUser2().getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void removeEntityById(Long id) {
        String sql = "DELETE FROM friendships WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Friendship getEntityById(Long id) {
        String sql = "SELECT * FROM friendships WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Long u1Id = rs.getLong("user1_id");
                Long u2Id = rs.getLong("user2_id");

                User u1 = userRepo.getEntityById(u1Id);
                User u2 = userRepo.getEntityById(u2Id);

                return new Friendship(id, u1, u2);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Friendship> getAllEntities() {
        List<Friendship> friendships = new ArrayList<>();
        String sql = "SELECT * FROM friendships";
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Long id = rs.getLong("id");
                Long u1Id = rs.getLong("user1_id");
                Long u2Id = rs.getLong("user2_id");

                User u1 = userRepo.getEntityById(u1Id);
                User u2 = userRepo.getEntityById(u2Id);

                if (u1 != null && u2 != null) {
                    friendships.add(new Friendship(id, u1, u2));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return friendships;
    }
}