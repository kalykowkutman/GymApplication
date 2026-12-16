package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.FitnessMember;
import kg.alatoo.gym.domain.GroupClass;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcGroupClassRepository implements GroupClassRepository {
    private static final RowMapper<GroupClass> MAPPER = (rs, i) ->
            new GroupClass(rs.getString("id"), rs.getString("title"), rs.getInt("capacity"));

    private final JdbcTemplate jdbc;

    public JdbcGroupClassRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void insert(GroupClass c) {
        jdbc.update("INSERT INTO group_class (id, title, capacity) VALUES (?, ?, ?)",
                c.getId(), c.getTitle(), c.getCapacity());
    }

    @Override
    public void update(GroupClass c) {
        jdbc.update("UPDATE group_class SET title = ?, capacity = ? WHERE id = ?",
                c.getTitle(), c.getCapacity(), c.getId());
    }

    @Override
    public boolean deleteById(String id) {
        return jdbc.update("DELETE FROM group_class WHERE id = ?", id) > 0;
    }

    @Override
    public Optional<GroupClass> findById(String id) {
        return jdbc.query("SELECT * FROM group_class WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<GroupClass> findAll() {
        return jdbc.query("SELECT * FROM group_class ORDER BY id", MAPPER);
    }

    @Override
    public void addEnrollment(String memberId, String classId) {
        jdbc.update("INSERT INTO enrollment (member_id, class_id) VALUES (?, ?)", memberId, classId);
    }

    @Override
    public boolean removeEnrollment(String memberId, String classId) {
        return jdbc.update("DELETE FROM enrollment WHERE member_id = ? AND class_id = ?", memberId, classId) > 0;
    }

    @Override
    public boolean isEnrolled(String memberId, String classId) {
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM enrollment WHERE member_id = ? AND class_id = ?", Integer.class, memberId, classId);
        return n != null && n > 0;
    }

    @Override
    public int countParticipants(String classId) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM enrollment WHERE class_id = ?", Integer.class, classId);
        return n == null ? 0 : n;
    }

    @Override
    public List<FitnessMember> findParticipants(String classId) {
        return jdbc.query("""
                SELECT m.* FROM member m JOIN enrollment e ON e.member_id = m.id
                WHERE e.class_id = ? ORDER BY m.id""", MemberRowMapper.INSTANCE, classId);
    }

    @Override
    public List<GroupClass> findClassesOfMember(String memberId) {
        return jdbc.query("""
                SELECT c.* FROM group_class c JOIN enrollment e ON e.class_id = c.id
                WHERE e.member_id = ? ORDER BY c.id""", MAPPER, memberId);
    }
}
