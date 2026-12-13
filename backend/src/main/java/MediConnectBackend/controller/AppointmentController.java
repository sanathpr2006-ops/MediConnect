
package MediConnectBackend.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import MediConnectBackend.model.Appointment;
import MediConnectBackend.repository.AppointmentRepository;
import MediConnectBackend.repository.PatientRepository;
import MediConnectBackend.service.SmsService;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final SmsService smsService;

    public AppointmentController(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            SmsService smsService) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.smsService = smsService;
    }

    // Book appointment
    @PostMapping
    public ResponseEntity<String> addAppointment(
            @RequestBody Appointment appointment) {

        try {
            LocalDate date = LocalDate.parse(
                    appointment.getAppointmentDate());

            LocalTime time = LocalTime.parse(
                    appointment.getAppointmentTime());

            // Monday to Friday only
            DayOfWeek day = date.getDayOfWeek();

            if (day == DayOfWeek.SATURDAY
                    || day == DayOfWeek.SUNDAY) {

                return ResponseEntity.badRequest()
                        .body("Appointments are not available on weekends.");
            }

            // Working hours: 10 AM to 6 PM
            if (time.isBefore(LocalTime.of(10, 0))
                    || time.isAfter(LocalTime.of(17, 50))) {

                return ResponseEntity.badRequest()
                        .body("Appointments are available from 10:00 AM to 5:50 PM.");
            }

            // Ten-minute slots only
            if (time.getMinute() % 10 != 0
                    || time.getSecond() != 0
                    || time.getNano() != 0) {

                return ResponseEntity.badRequest()
                        .body("Please select a valid 10-minute appointment slot.");
            }

        } catch (DateTimeParseException
                | NullPointerException e) {

            return ResponseEntity.badRequest()
                    .body("Invalid appointment date or time.");
        }

        try {
            boolean saved =
                    appointmentRepository.addAppointment(appointment);

            if (!saved) {
                return ResponseEntity.badRequest()
                        .body("Unable to book appointment.");
            }

            String phone = patientRepository.getPhoneByPatientName(
                    appointment.getPatientName());

            if (phone != null && !phone.trim().isEmpty()) {

                smsService.sendAppointmentConfirmation(
                        phone,
                        appointment.getPatientName(),
                        appointment.getDoctorName(),
                        appointment.getAppointmentDate(),
                        appointment.getAppointmentTime()
                );
            }

            return ResponseEntity.ok(
                    "Appointment booked successfully! Simulated SMS confirmation generated.");

        } catch (DuplicateKeyException e) {

            return ResponseEntity.badRequest()
                    .body("This doctor already has an appointment at this date and time. Please select another slot.");
        }
    }

    // Get all appointments
    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {

        return ResponseEntity.ok(
                appointmentRepository.getAllAppointments());
    }

    // Update appointment status
    @PutMapping("/{appointmentId}/status")
    public ResponseEntity<String> updateAppointmentStatus(
            @PathVariable Integer appointmentId,
            @RequestParam String status) {

        if (!"COMPLETED".equals(status)
                && !"CANCELLED".equals(status)) {

            return ResponseEntity.badRequest()
                    .body("Invalid appointment status.");
        }

        boolean updated =
                appointmentRepository.updateAppointmentStatus(
                        appointmentId, status);

        if (!updated) {
            return ResponseEntity.notFound().build();
        }

        Appointment appointment = appointmentRepository
                .getAllAppointments()
                .stream()
                .filter(a -> a.getAppointmentId().equals(appointmentId))
                .findFirst()
                .orElse(null);

        if (appointment != null) {

            String phone = patientRepository.getPhoneByPatientName(
                    appointment.getPatientName());

            if (phone != null && !phone.trim().isEmpty()) {

                smsService.sendStatusNotification(
                        phone,
                        appointment.getPatientName(),
                        appointment.getDoctorName(),
                        appointment.getAppointmentDate(),
                        appointment.getAppointmentTime(),
                        status
                );
            }
        }

        return ResponseEntity.ok(
                "Appointment status updated! Simulated notification generated.");
    }
}
