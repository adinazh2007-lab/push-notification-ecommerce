package kz.nku.push.repository;

import kz.nku.push.model.PushNotification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** PostgreSQL implementation of the repository (plain JDBC). */
public class PostgresPushNotificationRepository implements PushNotificationRepository {

    private final String url;
    private final String user;
    private final String password;

    public PostgresPushNotificationRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        createTableIfMissing();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private void createTableIfMissing() {
        String sql = """
                CREATE TABLE IF NOT EXISTS push_notifications (
                    id         SERIAL PRIMARY KEY,
                    user_id    INTEGER      NOT NULL,
                    title      VARCHAR(100) NOT NULL,
                    message    TEXT         NOT NULL,
                    type       VARCHAR(30)  NOT NULL,
                    status     VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
                    created_at TIMESTAMP    NOT NULL DEFAULT NOW()
                )""";
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Cannot connect to PostgreSQL: " + e.getMessage(), e);
        }
    }

    @Override
    public PushNotification save(PushNotification n) {
        String sql = "INSERT INTO push_notifications (user_id, title, message, type, status, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, n.getUserId());
            ps.setString(2, n.getTitle());
            ps.setString(3, n.getMessage());
            ps.setString(4, n.getType());
            ps.setString(5, n.getStatus());
            ps.setTimestamp(6, Timestamp.valueOf(n.getCreatedAt()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) n.setId(rs.getLong(1));
            }
            return n;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<PushNotification> findById(Long id) {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM push_notifications WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<PushNotification> findAll() {
        List<PushNotification> list = new ArrayList<>();
        try (Connection c = connect(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM push_notifications ORDER BY id")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public boolean update(PushNotification n) {
        String sql = "UPDATE push_notifications SET user_id = ?, title = ?, message = ?, type = ?, status = ? WHERE id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, n.getUserId());
            ps.setString(2, n.getTitle());
            ps.setString(3, n.getMessage());
            ps.setString(4, n.getType());
            ps.setString(5, n.getStatus());
            ps.setLong(6, n.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM push_notifications WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getStorageName() {
        return "PostgreSQL";
    }

    private PushNotification map(ResultSet rs) throws SQLException {
        PushNotification n = new PushNotification();
        n.setId(rs.getLong("id"));
        n.setUserId(rs.getLong("user_id"));
        n.setTitle(rs.getString("title"));
        n.setMessage(rs.getString("message"));
        n.setType(rs.getString("type"));
        n.setStatus(rs.getString("status"));
        n.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return n;
    }
}
