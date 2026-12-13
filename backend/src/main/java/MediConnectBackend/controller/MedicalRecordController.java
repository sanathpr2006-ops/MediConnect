
package MediConnectBackend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import MediConnectBackend.model.MedicalRecord;
import MediConnectBackend.repository.MedicalRecordRepository;

@RestController
@RequestMapping("/api/medical-records")
@CrossOrigin(origins = "*")
public class MedicalRecordController {

    private final MedicalRecordRepository medicalRecordRepository;

    public MedicalRecordController(
            MedicalRecordRepository medicalRecordRepository) {

        this.medicalRecordRepository = medicalRecordRepository;
    }

    // Get all medical records
    @GetMapping
    public ResponseEntity<List<MedicalRecord>> getAllRecords() {

        return ResponseEntity.ok(
            medicalRecordRepository.getAllRecords()
        );
    }

    // Get records by patient name
    @GetMapping("/patient/{patientName}")
    public ResponseEntity<List<MedicalRecord>> getRecordsByPatient(
            @PathVariable String patientName) {

        return ResponseEntity.ok(
            medicalRecordRepository.getRecordsByPatient(patientName)
        );
    }
}
