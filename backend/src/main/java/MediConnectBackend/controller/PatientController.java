
package MediConnectBackend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import MediConnectBackend.model.Patient;
import MediConnectBackend.repository.PatientRepository;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "*")
public class PatientController {

    private final PatientRepository patientRepository;

    public PatientController(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // Add patient
    @PostMapping
    public ResponseEntity<String> addPatient(
            @RequestBody Patient patient) {

        try {
            int result = patientRepository.addPatient(patient);

            if (result > 0) {
                return ResponseEntity.ok(
                        "Patient registered successfully!");
            }

            return ResponseEntity.badRequest()
                    .body("Patient registration failed.");

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity.internalServerError()
                    .body("Database error: " + e.getMessage());
        }
    }

    // View all patients
    @GetMapping
    public List<Patient> getAllPatients() {
        return patientRepository.getAllPatients();
    }

    // Delete patient
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePatient(
            @PathVariable int id) {

        int result = patientRepository.deletePatient(id);

        if (result > 0) {
            return ResponseEntity.ok(
                    "Patient deleted successfully!");
        }

        return ResponseEntity.notFound().build();
    }
}
