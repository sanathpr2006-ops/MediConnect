
package MediConnectBackend.service;

import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import MediConnectBackend.model.Appointment;
import MediConnectBackend.repository.AppointmentRepository;
import MediConnectBackend.repository.PatientRepository;

@Component
public class AppointmentReminderScheduler {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final SmsService smsService;

    public AppointmentReminderScheduler(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            SmsService smsService) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.smsService = smsService;
    }

    // Run every 60 seconds for testing
    
    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Kolkata")
    	public void sendTomorrowReminders() {

    	    List<Appointment> appointments =
    	            appointmentRepository.getTomorrowAppointments();

    	    for (Appointment appointment : appointments) {

    	        String phone = patientRepository.getPhoneByPatientName(
    	                appointment.getPatientName());

    	        if (phone != null && !phone.trim().isEmpty()) {

    	            boolean recorded = appointmentRepository.markReminderSent(
    	                    appointment.getAppointmentId());

    	            if (recorded) {

    	                smsService.sendAppointmentReminder(
    	                        phone,
    	                        appointment.getPatientName(),
    	                        appointment.getDoctorName(),
    	                        appointment.getAppointmentDate(),
    	                        appointment.getAppointmentTime()
    	                );
    	            }
    	        }
    	    }

    	    System.out.println(
    	            "Appointment reminder check completed. "
    	            + "Appointments found: " + appointments.size());
    	}
}
