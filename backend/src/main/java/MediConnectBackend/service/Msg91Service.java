
package MediConnectBackend.service;

import org.springframework.stereotype.Service;

import MediConnectBackend.config.SmsConfig;

@Service
public class Msg91Service {

    private static final String API_URL =
            "https://control.msg91.com/api/v5/flow";

    private final SmsConfig smsConfig;

    public Msg91Service(SmsConfig smsConfig) {
        this.smsConfig = smsConfig;
    }

    public void testConnection() {

        System.out.println("MSG91 service initialized.");
        System.out.println("API endpoint: " + API_URL);

        System.out.println("Sending enabled: "
                + smsConfig.isEnabled());

        System.out.println("Configuration ready: "
                + smsConfig.isConfigured());

        System.out.println("Real SMS sending is currently disabled.");
    }

    public void prepareRequest(String phone, String patientName) {

        if (!smsConfig.isReadyForSending()) {
            System.out.println("MSG91 is not enabled or configured.");
            return;
        }

        System.out.println("MSG91 configuration is ready.");
        System.out.println("Recipient: " + phone);
        System.out.println("Patient: " + patientName);
        System.out.println("Real SMS sending is still disabled.");
    }
}
