
package MediConnectBackend.repository;

import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import MediConnectBackend.model.User;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean registerUser(User user, String passwordHash) {

        String sql = "INSERT INTO mc_users "
                + "(full_name, email, password_hash, role) "
                + "VALUES (?, ?, ?, ?)";

        int rows = jdbcTemplate.update(
                sql,
                user.getFullName(),
                user.getEmail(),
                passwordHash,
                "PATIENT"
        );

        return rows > 0;
    }

    public Map<String, Object> findByEmail(String email) {

        String sql = "SELECT * FROM mc_users WHERE email = ?";

        return jdbcTemplate.queryForMap(sql, email);
    }
}
