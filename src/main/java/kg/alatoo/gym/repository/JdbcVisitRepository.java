package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.Visit;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class JdbcVisitRepository implements VisitRepository {
    private final JdbcTemplate jdbc;

    public JdbcVisitRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void insert(String memberId, LocalDateTime time) {
        jdbc.update("INSERT INTO visit (member_id, visited_at) VALUES (?, ?)", memberId, Timestamp.valueOf(time));
    }

    @Override
    public List<Visit> findByMember(String memberId) {
        return jdbc.query("SELECT * FROM visit WHERE member_id = ? ORDER BY visited_at DESC, id DESC",
                (rs, i) -> new Visit(rs.getLong("id"), rs.getString("member_id"),
                        rs.getTimestamp("visited_at").toLocalDateTime()),
                memberId);
    }

    @Override
    public int countByMember(String memberId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM visit WHERE member_id = ?", Integer.class, memberId);
        return n == null ? 0 : n;
    }

    @Override
    public Map<String, Integer> countAllByMember() {
        Map<String, Integer> result = new LinkedHashMap<>();
        jdbc.query("SELECT member_id, COUNT(*) AS cnt FROM visit GROUP BY member_id ORDER BY member_id",
                rs -> { result.put(rs.getString("member_id"), rs.getInt("cnt")); });
        return result;
    }
}
