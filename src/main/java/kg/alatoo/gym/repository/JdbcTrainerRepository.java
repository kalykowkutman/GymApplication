package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.Trainer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcTrainerRepository implements TrainerRepository {
    private static final RowMapper<Trainer> MAPPER = (rs, i) ->
            new Trainer(rs.getString("license"), rs.getString("name"), rs.getString("specialization"));

    private final JdbcTemplate jdbc;

    public JdbcTrainerRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void insert(Trainer t) {
        jdbc.update("INSERT INTO trainer (license, name, specialization) VALUES (?, ?, ?)",
                t.getLicense(), t.getName(), t.getSpecialization());
    }

    @Override
    public void update(Trainer t) {
        jdbc.update("UPDATE trainer SET name = ?, specialization = ? WHERE license = ?",
                t.getName(), t.getSpecialization(), t.getLicense());
    }

    @Override
    public boolean deleteById(String license) {
        return jdbc.update("DELETE FROM trainer WHERE license = ?", license) > 0;
    }

    @Override
    public Optional<Trainer> findById(String license) {
        return jdbc.query("SELECT * FROM trainer WHERE license = ?", MAPPER, license).stream().findFirst();
    }

    @Override
    public List<Trainer> findAll() {
        return jdbc.query("SELECT * FROM trainer ORDER BY license", MAPPER);
    }
}
