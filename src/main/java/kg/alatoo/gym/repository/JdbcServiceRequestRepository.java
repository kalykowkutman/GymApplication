package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.MembershipType;
import kg.alatoo.gym.domain.ServiceRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcServiceRequestRepository implements ServiceRequestRepository {
    private static final String SELECT = """
            SELECT r.id, r.member_id, m.name AS member_name, m.type AS member_type,
                   r.type, r.status, r.created_at
            FROM service_request r JOIN member m ON m.id = r.member_id""";

    private static final RowMapper<ServiceRequest> MAPPER = (rs, i) -> new ServiceRequest(
            rs.getLong("id"), rs.getString("member_id"), rs.getString("member_name"),
            MembershipType.valueOf(rs.getString("member_type")),
            ServiceRequest.Type.valueOf(rs.getString("type")),
            ServiceRequest.Status.valueOf(rs.getString("status")),
            rs.getTimestamp("created_at").toLocalDateTime());

    /** Priority of the member's type first, then the oldest request. */
    private static final Comparator<ServiceRequest> QUEUE_ORDER =
            Comparator.comparingInt(ServiceRequest::getPriority).thenComparingLong(ServiceRequest::getId);

    private final JdbcTemplate jdbc;

    public JdbcServiceRequestRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public ServiceRequest insert(String memberId, ServiceRequest.Type type) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO service_request (member_id, type, status, created_at) VALUES (?, ?, ?, ?)",
                    new String[]{"id"});
            ps.setString(1, memberId);
            ps.setString(2, type.name());
            ps.setString(3, ServiceRequest.Status.NEW.name());
            ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            return ps;
        }, keys);
        Number key = keys.getKey();
        if (key == null) throw new IllegalStateException("No generated key for service request");
        return jdbc.query(SELECT + " WHERE r.id = ?", MAPPER, key.longValue()).get(0);
    }

    @Override
    public void updateStatus(long id, ServiceRequest.Status status) {
        jdbc.update("UPDATE service_request SET status = ? WHERE id = ?", status.name(), id);
    }

    @Override
    public Optional<ServiceRequest> findNextPending() {
        return findPending().stream().findFirst();
    }

    @Override
    public List<ServiceRequest> findPending() {
        return jdbc.query(SELECT + " WHERE r.status = 'NEW'", MAPPER).stream().sorted(QUEUE_ORDER).toList();
    }

    @Override
    public List<ServiceRequest> findProcessed() {
        return jdbc.query(SELECT + " WHERE r.status <> 'NEW' ORDER BY r.id DESC", MAPPER);
    }

    @Override
    public List<ServiceRequest> findByMember(String memberId) {
        return jdbc.query(SELECT + " WHERE r.member_id = ? ORDER BY r.id DESC", MAPPER, memberId);
    }

    @Override
    public int countByStatus(ServiceRequest.Status status) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM service_request WHERE status = ?",
                Integer.class, status.name());
        return n == null ? 0 : n;
    }
}
