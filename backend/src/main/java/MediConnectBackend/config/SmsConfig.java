
package MediConnectBackend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SmsConfig {

    @Value("${msg91.authkey:}")
    private String authKey;

    @Value("${msg91.template-id:}")
    private String templateId;

    @Value("${msg91.sender-id:}")
    private String senderId;

    @Value("${msg91.enabled:false}")
    private boolean enabled;

    public String getAuthKey() {
        return authKey;
    }

    public String getTemplateId() {
        return templateId;
    }

    public String getSenderId() {
        return senderId;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isConfigured() {
        return authKey != null && !authKey.isBlank()
                && templateId != null && !templateId.isBlank()
                && senderId != null && !senderId.isBlank();
    }

    public boolean isReadyForSending() {
        return enabled && isConfigured();
    }
}
