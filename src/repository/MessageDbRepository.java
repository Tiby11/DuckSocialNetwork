package repository;

import domain.message.Message;
import domain.user.User;
import observer.MessageObserver;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MessageDbRepository implements Repository<Long, Message> {
    private UserDbRepository userRepo;

    public MessageDbRepository(UserDbRepository userRepo) {
        this.userRepo = userRepo;
    }

    private Connection getConnection() {
        return DbConnection.getConnection();
    }

    public Long getNextId() {
        String sql = "SELECT MAX(id) AS max_id FROM messages";
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getLong("max_id") + 1;
        } catch (SQLException e) { e.printStackTrace(); }
        return 1L;
    }

    @Override
    public void addEntity(Message message) {
        String sql = "INSERT INTO messages (id, from_user_id, message_text, date_sent, reply_id) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, message.getId());
            ps.setLong(2, message.getFrom().getId());
            ps.setString(3, message.getMessage());
            ps.setTimestamp(4, Timestamp.valueOf(message.getDate()));
            if (message.getReply() != null)
                ps.setLong(5, message.getReply().getId());
            else
                ps.setNull(5, Types.BIGINT);
            ps.executeUpdate();

            String sqlRec = "INSERT INTO message_recipients (message_id, recipient_id) VALUES (?, ?)";
            try (PreparedStatement psRec = getConnection().prepareStatement(sqlRec)) {
                for (User u : message.getTo()) {
                    psRec.setLong(1, message.getId());
                    psRec.setLong(2, u.getId());
                    psRec.executeUpdate();
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<Message> getConversation(Long id1, Long id2) {
        List<Message> messages = new ArrayList<>();
        String sql = """
            SELECT m.* FROM messages m
            JOIN message_recipients mr ON m.id = mr.message_id
            WHERE (m.from_user_id = ? AND mr.recipient_id = ?)
               OR (m.from_user_id = ? AND mr.recipient_id = ?)
            ORDER BY m.date_sent ASC
        """;

        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, id1); ps.setLong(2, id2);
            ps.setLong(3, id2); ps.setLong(4, id1);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    messages.add(extractMessage(rs));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return messages;
    }

    private Message extractMessage(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long fromId = rs.getLong("from_user_id");
        String text = rs.getString("message_text");
        LocalDateTime date = rs.getTimestamp("date_sent").toLocalDateTime();
        Long replyId = rs.getLong("reply_id");

        User from = userRepo.getEntityById(fromId);
        List<User> to = getRecipientsForMessage(id);

        Message msg = new Message(id, from, to, text, date);
        if (replyId != 0) {
            Message replyMsg = new Message(replyId, null, null, "Mesaj original...", null);
            msg.setReply(replyMsg);
        }
        return msg;
    }

    private List<User> getRecipientsForMessage(Long msgId) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT recipient_id FROM message_recipients WHERE message_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setLong(1, msgId);
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    users.add(userRepo.getEntityById(rs.getLong("recipient_id")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    @Override public void removeEntityById(Long id) {

    }
    @Override public Message getEntityById(Long id) {
        return null;
    }
    @Override public List<Message> getAllEntities() {
        return new ArrayList<>();
    }
}