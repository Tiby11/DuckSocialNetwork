package repository;

import domain.friendship.FriendRequest;
import domain.user.User;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FriendRequestDbRepository implements PagingRepository<Long, FriendRequest> {
    private UserDbRepository userRepo;

    public FriendRequestDbRepository(UserDbRepository userRepo) {
        this.userRepo = userRepo;
    }

    private Connection getConnection() { return DbConnection.getConnection(); }

    public Long getNextId() {
        String sql = "SELECT MAX(id) AS max_id FROM friend_requests";
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getLong("max_id") + 1;
        } catch (SQLException e) { e.printStackTrace(); }
        return 1L;
    }

    @Override
    public void addEntity(FriendRequest entity) {
        String sql = "INSERT INTO friend_requests (id, from_user_id, to_user_id, status, date_sent) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, entity.getId());
            ps.setLong(2, entity.getFrom().getId());
            ps.setLong(3, entity.getTo().getId());
            ps.setString(4, entity.getStatus());
            ps.setTimestamp(5, Timestamp.valueOf(entity.getDate()));
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updateStatus(Long id, String newStatus) {
        String sql = "UPDATE friend_requests SET status = ? WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    @Override
    public Page<FriendRequest> findAll(Pageable pageable) {
        return null;
    }

    public List<FriendRequest> getRequestsForUser(Long userId) {
        List<FriendRequest> requests = new ArrayList<>();
        String sql = "SELECT * FROM friend_requests WHERE to_user_id = ? AND status = 'pending'";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    requests.add(extractRequest(rs));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return requests;
    }

    private FriendRequest extractRequest(ResultSet rs) throws SQLException {
        return new FriendRequest(
                rs.getLong("id"),
                userRepo.getEntityById(rs.getLong("from_user_id")),
                userRepo.getEntityById(rs.getLong("to_user_id")),
                rs.getString("status"),
                rs.getTimestamp("date_sent").toLocalDateTime()
        );
    }

    @Override
    public void removeEntityById(Long id) {

    }

    @Override
    public FriendRequest getEntityById(Long id) {
        String sql = "SELECT * FROM friend_requests WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractRequest(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<FriendRequest> getAllEntities() {
        return null;
    }
}