
package kigali.clinic.rw.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.service.PrescriptionService;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    @Autowired
    private PrescriptionService prescriptionService;

    @Autowired
    private AppointmentRepository appointmentRepo;


    @PostMapping("/save")
    public ResponseEntity<?> savePrescription(
            @RequestParam UUID appointmentId,
            @RequestBody Prescription prescription) {

        String message = prescriptionService
                .savePrescription(prescription, appointmentId);

        if (message.equals("The appointment with that id does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }

        if (message.equals("Prescriptions are only for COMPLETED appointments")) {
            return new ResponseEntity<>(message, HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(message, HttpStatus.CREATED);
    }

    // Part C2, Get prescriptions of an appointment
    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> getPrescriptionsByAppointment( @PathVariable UUID appointmentId) {

        Optional<Appointment> existing = appointmentRepo.findById(appointmentId);

        if (existing.isEmpty()) {
            return new ResponseEntity<>("The appointment with that id does not exist", HttpStatus.NOT_FOUND);
        }

        List<Prescription> prescriptions = prescriptionService.getPrescriptionsByAppointment(existing.get());

        return new ResponseEntity<>(prescriptions, HttpStatus.OK);
    }

    // Part2 C3; Prescription history of a patient
    @GetMapping("/patient/{ssNumber}")
    public ResponseEntity<?> getPatientPrescriptionHistory( @PathVariable String ssNumber) {

        List<Prescription> prescriptions = prescriptionService.getPatientPrescriptionHistory(ssNumber);

        return new ResponseEntity<>(prescriptions, HttpStatus.OK);
    }

    //Part2 C4 
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updatePrescription(@PathVariable UUID id, @RequestBody Prescription prescription) {

        String message = prescriptionService.updatePrescription(id, prescription);

        if (message.equals("The prescription with that id does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(message, HttpStatus.OK);
    }

    // Part4
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deletePrescription(@PathVariable UUID id) {

        String message = prescriptionService.deletePrescription(id);

        if (message.equals("The prescription with that id does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(message, HttpStatus.OK);
    }

    // Bonus 1: Most prescribed medicines
    @GetMapping(value = "/stats/top-medicines", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getMostPrescribedMedicines() {

        List<Object[]> medicines =prescriptionService.getMostPrescribedMedicines();

    return new ResponseEntity<>(medicines, HttpStatus.OK);
    }
}
