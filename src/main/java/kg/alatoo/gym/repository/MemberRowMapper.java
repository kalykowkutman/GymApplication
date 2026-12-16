package kg.alatoo.gym.repository;

import kg.alatoo.gym.domain.*;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Builds the right subclass of FitnessMember from a row of the member table. */
final class MemberRowMapper implements RowMapper<FitnessMember> {
    static final MemberRowMapper INSTANCE = new MemberRowMapper();

    private MemberRowMapper() { }

    @Override
    public FitnessMember mapRow(ResultSet rs, int rowNum) throws SQLException {
        MembershipType type = MembershipType.valueOf(rs.getString("type"));
        String id = rs.getString("id");
        String name = rs.getString("name");
        int age = rs.getInt("age");
        double fee = rs.getBigDecimal("monthly_fee").doubleValue();
        return switch (type) {
            case BASIC, STANDARD -> new FitnessMember(id, name, age, type, fee);
            case STUDENT -> {
                BigDecimal discount = rs.getBigDecimal("discount");
                yield new StudentMember(id, name, age, fee, rs.getString("university"),
                        discount == null ? 0 : discount.doubleValue());
            }
            case CORPORATE -> new CorporateMember(id, name, age, fee, rs.getString("company"), rs.getInt("employees"));
            case PREMIUM -> {
                PremiumMember p = new PremiumMember(id, name, age, fee, rs.getInt("free_sessions"));
                p.setTrainerLicense(rs.getString("trainer_license"));
                yield p;
            }
        };
    }
}
