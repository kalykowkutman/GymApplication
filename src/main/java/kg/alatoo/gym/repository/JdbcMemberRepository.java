package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Types;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcMemberRepository implements MemberRepository {
    private static final String INSERT = """
            INSERT INTO member (id, type, name, age, monthly_fee, company, employees,
                                university, discount, free_sessions, trainer_license)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
    private static final String UPDATE = """
            UPDATE member SET type = ?, name = ?, age = ?, monthly_fee = ?, company = ?, employees = ?,
                              university = ?, discount = ?, free_sessions = ?, trainer_license = ?
            WHERE id = ?""";

    private static final int[] INSERT_TYPES = {Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.INTEGER,
            Types.NUMERIC, Types.VARCHAR, Types.INTEGER, Types.VARCHAR, Types.NUMERIC, Types.INTEGER, Types.VARCHAR};
    private static final int[] UPDATE_TYPES = {Types.VARCHAR, Types.VARCHAR, Types.INTEGER,
            Types.NUMERIC, Types.VARCHAR, Types.INTEGER, Types.VARCHAR, Types.NUMERIC, Types.INTEGER, Types.VARCHAR,
            Types.VARCHAR};

    private final JdbcTemplate jdbc;

    public JdbcMemberRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void insert(FitnessMember m) {
        Object[] x = extras(m);
        jdbc.update(INSERT,
                new Object[]{m.getId(), m.getType().name(), m.getName(), m.getAge(), m.getMonthlyFee(),
                        x[0], x[1], x[2], x[3], x[4], x[5]},
                INSERT_TYPES);
    }

    @Override
    public void update(FitnessMember m) {
        Object[] x = extras(m);
        jdbc.update(UPDATE,
                new Object[]{m.getType().name(), m.getName(), m.getAge(), m.getMonthlyFee(),
                        x[0], x[1], x[2], x[3], x[4], x[5], m.getId()},
                UPDATE_TYPES);
    }

    /** company, employees, university, discount, freeSessions, trainerLicense (null for other types). */
    private static Object[] extras(FitnessMember m) {
        Object[] x = new Object[6];
        if (m instanceof CorporateMember c) {
            x[0] = c.getCompany();
            x[1] = c.getEmployees();
        } else if (m instanceof StudentMember s) {
            x[2] = s.getUniversity();
            x[3] = s.getDiscount();
        } else if (m instanceof PremiumMember p) {
            x[4] = p.getFreeSessions();
            x[5] = p.getTrainerLicense();
        }
        return x;
    }

    @Override
    public boolean deleteById(String id) {
        return jdbc.update("DELETE FROM member WHERE id = ?", id) > 0;
    }

    @Override
    public Optional<FitnessMember> findById(String id) {
        return jdbc.query("SELECT * FROM member WHERE id = ?", MemberRowMapper.INSTANCE, id).stream().findFirst();
    }

    @Override
    public List<FitnessMember> findAll() {
        return jdbc.query("SELECT * FROM member ORDER BY id", MemberRowMapper.INSTANCE);
    }

    @Override
    public List<FitnessMember> findByType(MembershipType type) {
        return jdbc.query("SELECT * FROM member WHERE type = ? ORDER BY id", MemberRowMapper.INSTANCE, type.name());
    }

    @Override
    public boolean existsById(String id) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM member WHERE id = ?", Integer.class, id);
        return n != null && n > 0;
    }

    @Override
    public List<String> findAllIds() {
        return jdbc.queryForList("SELECT id FROM member", String.class);
    }

    @Override
    public int countByTrainer(String license) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM member WHERE trainer_license = ?", Integer.class, license);
        return n == null ? 0 : n;
    }

    @Override
    public List<FitnessMember> findByTrainer(String license) {
        return jdbc.query("SELECT * FROM member WHERE trainer_license = ? ORDER BY id",
                MemberRowMapper.INSTANCE, license);
    }
}
