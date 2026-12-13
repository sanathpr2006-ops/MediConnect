
package MediConnectBackend.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminDashboardController {

    private final JdbcTemplate jdbcTemplate;

    public AdminDashboardController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> getDashboard() {

        Map<String, Object> dashboard = new HashMap<>();

        Integer totalPatients = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mc_patients", Integer.class);

        Integer totalDoctors = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mc_doctors", Integer.class);

        Integer totalAppointments = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mc_appointments", Integer.class);

        Integer todayAppointments = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mc_appointments WHERE appointment_date = CURDATE()",
                Integer.class);

        List<Map<String, Object>> appointments = jdbcTemplate.queryForList(
                "SELECT appointment_id, patient_name, doctor_name, " +
                "appointment_date, appointment_time, status " +
                "FROM mc_appointments ORDER BY appointment_date DESC, appointment_time DESC");

        dashboard.put("totalPatients", totalPatients);
        dashboard.put("totalDoctors", totalDoctors);
        dashboard.put("totalAppointments", totalAppointments);
        dashboard.put("todayAppointments", todayAppointments);

        // Revenue is not available until payment records are implemented.
        dashboard.put("totalRevenue", null);

        dashboard.put("appointments", appointments);

        return dashboard;
    }
}
