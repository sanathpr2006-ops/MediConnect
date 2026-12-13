
package MediConnectBackend.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import MediConnectBackend.model.Patient;

@Repository
public class PatientRepository {

    private final JdbcTemplate jdbcTemplate;

    public PatientRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Add patient
    public int addPatient(Patient patient) {

        String sql = "INSERT INTO mc_patients "
                + "(full_name, email, phone, date_of_birth, "
                + "gender, blood_group, address) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        return jdbcTemplate.update(sql,
                patient.getFullName(),
                patient.getEmail(),
                patient.getPhone(),
                patient.getDateOfBirth(),
                patient.getGender(),
                patient.getBloodGroup(),
                patient.getAddress());
    }

    // Get all patients
    public List<Patient> getAllPatients() {

        String sql = "SELECT * FROM mc_patients";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Patient patient = new Patient();

            patient.setPatientId(rs.getInt("patient_id"));
            patient.setFullName(rs.getString("full_name"));
            patient.setEmail(rs.getString("email"));
            patient.setPhone(rs.getString("phone"));

            java.sql.Date dob = rs.getDate("date_of_birth");
            patient.setDateOfBirth(
                    dob == null ? null : dob.toString());

            patient.setGender(rs.getString("gender"));
            patient.setBloodGroup(rs.getString("blood_group"));
            patient.setAddress(rs.getString("address"));

            return patient;
        });
    }

    // Delete patient
    public int deletePatient(int patientId) {

        String sql = "DELETE FROM mc_patients WHERE patient_id = ?";

        return jdbcTemplate.update(sql, patientId);
    }

    // Find patient phone number using registered name
    public String getPhoneByPatientName(String patientName) {

        String sql =
                "SELECT phone FROM mc_patients WHERE LOWER(TRIM(full_name)) = LOWER(TRIM(?))";

        List<String> phones = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> rs.getString("phone"),
                patientName
        );

        // Avoid selecting the wrong person if names are duplicated
        if (phones.size() != 1) {
            return null;
        }

        return phones.get(0);
    }

}
