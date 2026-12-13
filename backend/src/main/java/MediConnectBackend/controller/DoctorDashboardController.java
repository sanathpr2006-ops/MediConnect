
package MediConnectBackend.controller;

import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/doctor-dashboard")
@CrossOrigin(origins = "*")
public class DoctorDashboardController {

    private final JdbcTemplate jdbcTemplate;

    public DoctorDashboardController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Find doctor profile using the logged-in email
    private Map<String, Object> findDoctor(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Doctor email is required");
        }

        List<Map<String, Object>> doctors = jdbcTemplate.queryForList(
            "SELECT doctor_id, full_name, email, specialization, " +
            "qualification, experience, consultation_fee, availability " +
            "FROM mc_doctors WHERE LOWER(email) = LOWER(?)",
            email.trim()
        );

        if (doctors.isEmpty()) {
            throw new IllegalArgumentException("Doctor profile not found");
        }

        return doctors.get(0);
    }

    // Dashboard data
    @GetMapping
    public ResponseEntity<?> getDashboard(@RequestParam String email) {
        try {
            Map<String, Object> doctor = findDoctor(email);
            String doctorName = doctor.get("full_name").toString();

            List<Map<String, Object>> appointments =
                jdbcTemplate.queryForList(
                    "SELECT appointment_id AS appointmentId, " +
                    "patient_name AS patientName, " +
                    "doctor_name AS doctorName, " +
                    "DATE_FORMAT(appointment_date, '%Y-%m-%d') AS appointmentDate, " +
                    "TIME_FORMAT(appointment_time, '%H:%i') AS appointmentTime, " +
                    "reason, status " +
                    "FROM mc_appointments " +
                    "WHERE LOWER(TRIM(doctor_name)) = LOWER(TRIM(?)) " +
                    "ORDER BY appointment_date ASC, appointment_time ASC",
                    doctorName
                );

            List<Map<String, Object>> patients =
                jdbcTemplate.queryForList(
                    "SELECT DISTINCT p.patient_id AS patientId, " +
                    "p.full_name AS fullName, p.email, p.phone, " +
                    "DATE_FORMAT(p.date_of_birth, '%Y-%m-%d') AS dateOfBirth, " +
                    "p.gender, p.blood_group AS bloodGroup, p.address " +
                    "FROM mc_patients p " +
                    "INNER JOIN mc_appointments a " +
                    "ON LOWER(TRIM(p.full_name)) = LOWER(TRIM(a.patient_name)) " +
                    "WHERE LOWER(TRIM(a.doctor_name)) = LOWER(TRIM(?)) " +
                    "ORDER BY p.full_name",
                    doctorName
                );

            Integer todayAppointments = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mc_appointments " +
                "WHERE LOWER(TRIM(doctor_name)) = LOWER(TRIM(?)) " +
                "AND appointment_date = CURDATE()",
                Integer.class,
                doctorName
            );

            Integer pendingConsultations = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mc_appointments " +
                "WHERE LOWER(TRIM(doctor_name)) = LOWER(TRIM(?)) " +
                "AND UPPER(status) = 'BOOKED'",
                Integer.class,
                doctorName
            );

            Integer totalPatients = jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT LOWER(TRIM(patient_name))) " +
                "FROM mc_appointments " +
                "WHERE LOWER(TRIM(doctor_name)) = LOWER(TRIM(?))",
                Integer.class,
                doctorName
            );

            Map<String, Object> stats = new HashMap<>();
            stats.put("todayAppointments", todayAppointments);
            stats.put("pendingConsultations", pendingConsultations);
            stats.put("totalPatients", totalPatients);

            Map<String, Object> response = new HashMap<>();
            response.put("doctor", doctor);
            response.put("stats", stats);
            response.put("appointments", appointments);
            response.put("patients", patients);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Could not load doctor dashboard"));
        }
    }

    // Complete an appointment belonging to this doctor
    @PutMapping("/appointments/{appointmentId}/complete")
    public ResponseEntity<?> completeAppointment(
            @PathVariable Integer appointmentId,
            @RequestParam String email) {

        try {
            Map<String, Object> doctor = findDoctor(email);
            String doctorName = doctor.get("full_name").toString();

            int updated = jdbcTemplate.update(
                "UPDATE mc_appointments SET status = 'COMPLETED' " +
                "WHERE appointment_id = ? " +
                "AND LOWER(TRIM(doctor_name)) = LOWER(TRIM(?)) " +
                "AND UPPER(status) = 'BOOKED'",
                appointmentId, doctorName
            );

            if (updated == 0) {
                return ResponseEntity.badRequest().body(
                    Map.of("message",
                    "Appointment not found, not assigned to this doctor, or already completed.")
                );
            }

            return ResponseEntity.ok(
                Map.of("message", "Appointment completed successfully")
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Could not complete appointment"));
        }
    }

    // Get medical history for a patient assigned to this doctor
    @GetMapping("/patient-records")
    public ResponseEntity<?> getPatientRecords(
            @RequestParam String email,
            @RequestParam String patientName) {

        try {
            Map<String, Object> doctor = findDoctor(email);
            String doctorName = doctor.get("full_name").toString();

            Integer assigned = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mc_appointments " +
                "WHERE LOWER(TRIM(doctor_name)) = LOWER(TRIM(?)) " +
                "AND LOWER(TRIM(patient_name)) = LOWER(TRIM(?))",
                Integer.class, doctorName, patientName
            );

            if (assigned == null || assigned == 0) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "This patient is not assigned to this doctor"));
            }

            List<Map<String, Object>> records = jdbcTemplate.queryForList(
                "SELECT record_id AS recordId, patient_name AS patientName, " +
                "doctor_name AS doctorName, " +
                "DATE_FORMAT(consultation_date, '%Y-%m-%d') AS consultationDate, " +
                "diagnosis, prescription " +
                "FROM mc_medical_records " +
                "WHERE LOWER(TRIM(patient_name)) = LOWER(TRIM(?)) " +
                "ORDER BY consultation_date DESC",
                patientName
            );

            return ResponseEntity.ok(records);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Could not load medical records"));
        }
    }

    // Save a consultation record and prescription
    @PostMapping("/medical-records")
    public ResponseEntity<?> saveMedicalRecord(
            @RequestParam String email,
            @RequestBody Map<String, String> request) {

        try {
            Map<String, Object> doctor = findDoctor(email);
            String doctorName = doctor.get("full_name").toString();

            String patientName = request.get("patientName");
            String diagnosis = request.get("diagnosis");
            String prescription = request.get("prescription");
            String consultationDate = request.get("consultationDate");

            if (patientName == null || patientName.isBlank()
                    || diagnosis == null || diagnosis.isBlank()
                    || prescription == null || prescription.isBlank()
                    || consultationDate == null || consultationDate.isBlank()) {

                return ResponseEntity.badRequest().body(
                    Map.of("message", "Please complete all prescription fields")
                );
            }

            Integer assigned = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mc_appointments " +
                "WHERE LOWER(TRIM(doctor_name)) = LOWER(TRIM(?)) " +
                "AND LOWER(TRIM(patient_name)) = LOWER(TRIM(?))",
                Integer.class, doctorName, patientName
            );

            if (assigned == null || assigned == 0) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "This patient is not assigned to this doctor"));
            }

            Date sqlDate;
            try {
                sqlDate = Date.valueOf(consultationDate);
            } catch (IllegalArgumentException ex) {
                return ResponseEntity.badRequest().body(
                    Map.of("message", "Invalid consultation date")
                );
            }

            jdbcTemplate.update(
                "INSERT INTO mc_medical_records " +
                "(patient_name, doctor_name, consultation_date, diagnosis, prescription) " +
                "VALUES (?, ?, ?, ?, ?)",
                patientName.trim(), doctorName, sqlDate,
                diagnosis.trim(), prescription.trim()
            );

            return ResponseEntity.ok(
                Map.of("message", "Consultation record and prescription saved successfully")
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Could not save medical record"));
        }
    }
}
