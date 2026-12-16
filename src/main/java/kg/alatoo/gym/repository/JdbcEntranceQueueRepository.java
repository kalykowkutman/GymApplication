package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.FitnessMember;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcEntranceQueueRepository implements EntranceQueueRepository {
    private final JdbcTemplate jdbc;

    public JdbcEntranceQueueRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean offer(String memberId) {
        if (isWaiting(memberId)) return false;
        jdbc.update("INSERT INTO entrance_queue (member_id, arrived_at) VALUES (?, ?)",
                memberId, Timestamp.valueOf(LocalDateTime.now()));
        return true;
    }

    @Override
    public Optional<FitnessMember> poll() {
        Optional<FitnessMember> first = findAll().stream().findFirst();
        first.ifPresent(m -> jdbc.update("DELETE FROM entrance_queue WHERE member_id = ?", m.getId()));
        return first;
    }

    @Override
    public List<FitnessMember> findAll() {
        return jdbc.query("""
                SELECT m.* FROM member m JOIN entrance_queue q ON q.member_id = m.id
                ORDER BY q.id""", MemberRowMapper.INSTANCE);
    }

    @Override
    public boolean isWaiting(String memberId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM entrance_queue WHERE member_id = ?", Integer.class, memberId);
        return n != null && n > 0;
    }
}
