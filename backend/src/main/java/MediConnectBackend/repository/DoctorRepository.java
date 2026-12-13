
package MediConnectBackend.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import MediConnectBackend.model.Doctor;

@Repository
public class DoctorRepository {

    private final JdbcTemplate jdbcTemplate;

    public DoctorRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Add doctor
    public int addDoctor(Doctor doctor) {

        String sql = "INSERT INTO mc_doctors "
                + "(full_name, email, specialization, qualification, "
                + "experience, consultation_fee, availability) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        return jdbcTemplate.update(sql,
                doctor.getFullName(),
                doctor.getEmail(),
                doctor.getSpecialization(),
                doctor.getQualification(),
                doctor.getExperience(),
                doctor.getConsultationFee(),
                doctor.getAvailability());
    }

    // Display all doctors
    public List<Doctor> getAllDoctors() {

        String sql = "SELECT * FROM mc_doctors";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Doctor doctor = new Doctor();

            doctor.setDoctorId(rs.getInt("doctor_id"));
            doctor.setFullName(rs.getString("full_name"));
            doctor.setEmail(rs.getString("email"));
            doctor.setSpecialization(rs.getString("specialization"));
            doctor.setQualification(rs.getString("qualification"));
            doctor.setExperience(rs.getInt("experience"));
            doctor.setConsultationFee(rs.getDouble("consultation_fee"));
            doctor.setAvailability(rs.getString("availability"));

            return doctor;
        });
    }

    // Delete doctor
    public int deleteDoctor(int doctorId) {

        String sql = "DELETE FROM mc_doctors WHERE doctor_id = ?";

        return jdbcTemplate.update(sql, doctorId);
    }
}
