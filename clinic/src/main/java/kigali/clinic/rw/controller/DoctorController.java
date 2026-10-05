package kigali.clinic.rw.controller;

import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.service.DoctorService;

@RestController 
@RequestMapping (value = "/api/doctor")

public class DoctorController {

    @Autowired 
    private DoctorService doctorService;

    @PostMapping (value="/save", consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )

    public ResponseEntity<?> saveDoctor(@RequestBody Doctor doctor){
        

        String returnedMessage = doctorService.saveDoctor(doctor, doctor.getOfficeNumber()); 
        return new ResponseEntity<>(returnedMessage, HttpStatus.CREATED);

    }
    @GetMapping (value="/find/all", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAllDoctors(){
        List<Doctor> doctors = doctorService.getAllDoctors();
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }
    @GetMapping (value="/find/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getDoctorById(@RequestBody UUID id){
        Doctor doctor = doctorService.getDoctorById(id);
        if(doctor == null){
            return new ResponseEntity<>("Doctor with id "+id+" not found",HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(doctor, HttpStatus.OK);
    }
    //find doctor by specialization Quest5B1
    @GetMapping (value="/find/specialization", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getDoctorBySpecialization(@RequestParam String specializationName){
        List<Doctor> doctors = doctorService.getDoctorBySpecialization(specializationName);
        if (doctors.isEmpty()) {
            return new ResponseEntity<>("No doctors found with specialization " + specializationName, HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }
    //find doctors without office sorted by last name Quest5B2
    @GetMapping (value="/find/withoutoffice", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getDoctorsWithoutOffice(){

        List<Doctor> doctors = doctorService.getDoctorsWithoutOffice();
        if (doctors.isEmpty()) {
            return new ResponseEntity<>("No doctors found without office", HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }
    

    @PutMapping (value="/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateDoctor(@PathVariable UUID id, @RequestBody Doctor doctor){
        String returnedMessage = doctorService.updateDoctor(id, doctor);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }
    @DeleteMapping (value="/delete/{id}")
    public ResponseEntity<?> deleteDoctor(@PathVariable UUID id){
        String returnedMessage = doctorService.deleteDoctor(id);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }




    
}
