package kigali.clinic.rw.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;



import kigali.clinic.rw.service.PatientService;
import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Patient;


@RestController
@RequestMapping(value = "/api/patients")

public class PatientController {

    @Autowired 
    private PatientService patientService;

    @PostMapping(value = "/save", consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)

    public ResponseEntity<?> savePatient(@RequestBody Patient patient) {
        String returnedMessage = patientService.savePatient(patient);
        return new ResponseEntity<>(returnedMessage, HttpStatus.CREATED);
    }

    @GetMapping(value = "/find/all", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAllPatients(){
        List<Patient> patients = patientService.getAllPatients();
        return new ResponseEntity<>(patients, HttpStatus.OK);                   
    }

    
    @GetMapping(value = "/find/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getPatientById(@PathVariable UUID id){
        Patient patient = patientService.getPatientById(id);
        if (patient == null) {
            return new ResponseEntity<>("No patient found with id " + id, HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(patient, HttpStatus.OK);
    }
    //Quest4A1 PatiientbyLastName
    @GetMapping (value = "/by-last-name", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getPatientByLastName(@RequestParam String lastName){
        List<Patient> patients = patientService.getPatientByLastName(lastName);
        return new ResponseEntity<>(patients, HttpStatus.OK);
    }
    //Quest5A4 get patients by doctor id
    @GetMapping (value = "/of-doctor/{doctorId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getPatientsByDoctor(@PathVariable UUID doctorId){
        List<Patient> patients = patientService.getPatientsByDoctor(doctorId);
        if (patients == null) {
            return new ResponseEntity<>("The doctor with that id does not exist", HttpStatus.NOT_FOUND);  
        }
        if (patients.isEmpty()) {
            return new ResponseEntity<>("No patients found for doctor with id " + doctorId, HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(patients, HttpStatus.OK);
    }
    //Quest6C2 get frequent min and max patients
    @GetMapping(value = "/frequent", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getFrequentPatients(@RequestParam long min){
        List<Patient> patients = patientService.getFrequentPatients(min);
        if (patients.isEmpty()) {
            return new ResponseEntity<>("No patients found with at least " + min + " appointments", HttpStatus.NOT_FOUND);  
        }

        return new ResponseEntity<>(patients, HttpStatus.OK);
    }
    
    @PutMapping(value = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updatePatient(@PathVariable UUID id, @RequestBody Patient patient){
        String returnedMessage = patientService.updatePatient(id, patient);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    
    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> deletePatient(@PathVariable UUID id){
        String returnedMessage = patientService.deletePatient(id);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    
    // Part 2 D2; Get patient's upcoming appointments
    @GetMapping(value = "/{ssNumber}/upcoming", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getUpcomingAppointments( @PathVariable String ssNumber) {

        List<Appointment> appointments = patientService.getUpcomingAppointments(ssNumber);
        if (appointments == null) {
            return new ResponseEntity<>("That patient with that ssnumber does not exist", HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }

    
    

    
}
