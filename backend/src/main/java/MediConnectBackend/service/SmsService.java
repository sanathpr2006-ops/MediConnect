
package MediConnectBackend.service;

import org.springframework.stereotype.Service;

@Service
public class SmsService {

    private final Msg91Service msg91Service;

    public SmsService(Msg91Service msg91Service) {
        this.msg91Service = msg91Service;
    }

    public void sendAppointmentConfirmation(
            String phone,
            String patientName,
            String doctorName,
            String appointmentDate,
            String appointmentTime) {

        String message = "Hello " + patientName
                + ", your MediConnect appointment is confirmed. "
                + "Doctor: " + doctorName + ". "
                + "Date: " + appointmentDate + ". "
                + "Time: " + appointmentTime + ".";

        printNotification(phone, message);
        msg91Service.prepareRequest(phone, patientName);
    }

    public void sendStatusNotification(
            String phone,
            String patientName,
            String doctorName,
            String appointmentDate,
            String appointmentTime,
            String status) {

        String message = "Hello " + patientName
                + ", your MediConnect appointment with "
                + doctorName + " on " + appointmentDate
                + " at " + appointmentTime
                + " is now " + status + ".";

        printNotification(phone, message);
        msg91Service.prepareRequest(phone, patientName);
    }

    public void sendAppointmentReminder(
            String phone,
            String patientName,
            String doctorName,
            String appointmentDate,
            String appointmentTime) {

        String message = "Hello " + patientName
                + ", this is a reminder for your MediConnect appointment with "
                + doctorName + " on " + appointmentDate
                + " at " + appointmentTime + ".";

        printNotification(phone, message);
        msg91Service.prepareRequest(phone, patientName);
    }

    private void printNotification(String phone, String message) {

        System.out.println("\n========== MEDICONNECT SMS TEST ==========");
        System.out.println("To: " + phone);
        System.out.println("Message: " + message);
        System.out.println("Status: TEST MODE - NOT SENT");
        System.out.println("==========================================\n");
    }
}
