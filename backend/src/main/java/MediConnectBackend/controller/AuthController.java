
package MediConnectBackend.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import MediConnectBackend.model.User;
import MediConnectBackend.repository.UserRepository;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User user) {

        if (user.getFullName() == null || user.getFullName().isBlank()
                || user.getEmail() == null || user.getEmail().isBlank()
                || user.getPassword() == null
                || user.getPassword().length() < 8) {

            return ResponseEntity.badRequest()
                    .body("Enter your name, email and a password of at least 8 characters.");
        }

        try {
            String hashedPassword =
                    passwordEncoder.encode(user.getPassword());

            userRepository.registerUser(user, hashedPassword);

            return ResponseEntity.ok("Patient registered successfully!");

        } catch (org.springframework.dao.DuplicateKeyException e) {

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("This email is already registered.");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {

        try {
            Map<String, Object> savedUser =
                    userRepository.findByEmail(user.getEmail());

            String savedPassword =
                    (String) savedUser.get("password_hash");

            if (passwordEncoder.matches(
                    user.getPassword(), savedPassword)) {

                return ResponseEntity.ok(Map.of(
                        "message", "Login successful!",
                        "fullName", savedUser.get("full_name"),
                        "role", savedUser.get("role")
                ));
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password."));

        } catch (org.springframework.dao.EmptyResultDataAccessException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password."));
        }
    }
}
