
package MediConnectBackend.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import MediConnectBackend.model.Appointment;

@Repository
public class AppointmentRepository {

    private final JdbcTemplate jdbcTemplate;

    public AppointmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Add appointment
    public boolean addAppointment(Appointment appointment) {

        String sql = "INSERT INTO mc_appointments "
                + "(patient_name, doctor_name, appointment_date, "
                + "appointment_time, reason, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        int rows = jdbcTemplate.update(
                sql,
                appointment.getPatientName(),
                appointment.getDoctorName(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getReason(),
                "BOOKED"
        );

        return rows > 0;
    }

    // Get all appointments
    public List<Appointment> getAllAppointments() {

        String sql = "SELECT * FROM mc_appointments";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Appointment appointment = new Appointment();

            appointment.setAppointmentId(rs.getInt("appointment_id"));
            appointment.setPatientName(rs.getString("patient_name"));
            appointment.setDoctorName(rs.getString("doctor_name"));
            appointment.setAppointmentDate(rs.getString("appointment_date"));
            appointment.setAppointmentTime(rs.getString("appointment_time"));
            appointment.setReason(rs.getString("reason"));
            appointment.setStatus(rs.getString("status"));

            return appointment;
        });
    }

    // Get appointments scheduled for tomorrow
    public List<Appointment> getTomorrowAppointments() {

    	String sql = "SELECT a.* FROM mc_appointments a "
    	        + "LEFT JOIN mc_reminder_logs r "
    	        + "ON a.appointment_id = r.appointment_id "
    	        + "WHERE a.appointment_date = DATE_ADD(CURDATE(), INTERVAL 1 DAY) "
    	        + "AND a.status = 'BOOKED' "
    	        + "AND r.appointment_id IS NULL";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Appointment appointment = new Appointment();

            appointment.setAppointmentId(rs.getInt("appointment_id"));
            appointment.setPatientName(rs.getString("patient_name"));
            appointment.setDoctorName(rs.getString("doctor_name"));
            appointment.setAppointmentDate(rs.getString("appointment_date"));
            appointment.setAppointmentTime(rs.getString("appointment_time"));
            appointment.setReason(rs.getString("reason"));
            appointment.setStatus(rs.getString("status"));

            return appointment;
        });
    }

    // Update appointment status
    public boolean updateAppointmentStatus(
            Integer appointmentId, String status) {

        String sql = "UPDATE mc_appointments SET status = ? "
                + "WHERE appointment_id = ?";

        int rows = jdbcTemplate.update(sql, status, appointmentId);

        return rows > 0;
    }
 // Record that a reminder has been generated
    public boolean markReminderSent(Integer appointmentId) {

        String sql = "INSERT IGNORE INTO mc_reminder_logs "
                + "(appointment_id) VALUES (?)";

        int rows = jdbcTemplate.update(sql, appointmentId);

        return rows > 0;
    }
}
