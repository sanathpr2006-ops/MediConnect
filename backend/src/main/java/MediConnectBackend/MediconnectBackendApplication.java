
package MediConnectBackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

@SpringBootApplication
@EnableScheduling
@RestController
@CrossOrigin(origins = "*")
public class MediconnectBackendApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                MediconnectBackendApplication.class, args);

    }

    @GetMapping("/api/test")
    public String test() {

        return "MediConnect Backend is working!";

    }
}
