
package MediConnectBackend.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import MediConnectBackend.model.MedicalRecord;

@Repository
public class MedicalRecordRepository {

    private final JdbcTemplate jdbcTemplate;

    public MedicalRecordRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Get all medical records
    public List<MedicalRecord> getAllRecords() {

        String sql = "SELECT * FROM mc_medical_records";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            MedicalRecord record = new MedicalRecord();

            record.setRecordId(rs.getInt("record_id"));
            record.setPatientName(rs.getString("patient_name"));
            record.setDoctorName(rs.getString("doctor_name"));
            record.setConsultationDate(
                rs.getString("consultation_date")
            );
            record.setDiagnosis(rs.getString("diagnosis"));
            record.setPrescription(rs.getString("prescription"));

            return record;
        });
    }

    // Get medical records by patient name
    public List<MedicalRecord> getRecordsByPatient(String patientName) {

        String sql = "SELECT * FROM mc_medical_records "
                   + "WHERE patient_name = ? "
                   + "ORDER BY consultation_date DESC";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            MedicalRecord record = new MedicalRecord();

            record.setRecordId(rs.getInt("record_id"));
            record.setPatientName(rs.getString("patient_name"));
            record.setDoctorName(rs.getString("doctor_name"));
            record.setConsultationDate(
                rs.getString("consultation_date")
            );
            record.setDiagnosis(rs.getString("diagnosis"));
            record.setPrescription(rs.getString("prescription"));

            return record;
        }, patientName);
    }
}
