package kigali.clinic.rw.controller;

import java.util.List;
import java.util.UUID;
import java.sql.Date;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestParam;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.service.DoctorService;

@RestController 
@RequestMapping (value = "/api/doctors")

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
    @GetMapping (value="/by-specialization", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getDoctorBySpecialization(@RequestParam("name") String specializationName){
        List<Doctor> doctors = doctorService.getDoctorBySpecialization(specializationName);
        if (doctors.isEmpty()) {
            return new ResponseEntity<>("No doctors found with specialization " + specializationName, HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }
    //find doctors without office sorted by last name Quest5B2
    @GetMapping (value="/without-office", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getDoctorsWithoutOffice(){

        List<Doctor> doctors = doctorService.getDoctorsWithoutOffice();
        if (doctors.isEmpty()) {
            return new ResponseEntity<>("No doctors found without office", HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }

    //get doctor's appointments, with no cancelled one Part2 D1
    @GetMapping  (value="/{doctorId}/agenda", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getDoctorAgenda(@PathVariable UUID doctorId, @RequestParam @DateTimeFormat (iso = DateTimeFormat.ISO.DATE) Date date) {
        List<Appointment> agenda = doctorService.getDoctorAgenda(doctorId, date);

        if (agenda == null) {
            return new ResponseEntity<>("The doctor with that id does not exist", HttpStatus.NOT_FOUND);


        }
        return new ResponseEntity<>(agenda, HttpStatus.OK);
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




    
    //Adding specialization to doctor A1(Part2)
    @PutMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> addSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId) {
        String message = doctorService.addSpecialization(doctorId, specializationId);
        if (message.equals("The doctor with that id does not exist") || message.equals("That specialization does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }
        if (message.equals("The doctor already has that specialization")) {
            return new ResponseEntity<>(message, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(message, HttpStatus.OK);
    }

    //Removing specialization from doctor A2(Part2)
    @DeleteMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> removeSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId) {
        String message = doctorService.removeSpecialization(doctorId, specializationId);
        if (message.equals("The doctor with that id does not exist") || message.equals("That specialization does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }
        if (message.equals("The doctor does not have that specialization")) {
            return new ResponseEntity<>(message, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(message, HttpStatus.OK);
    }

    @PatchMapping("/{doctorId}/office")
    public ResponseEntity<?> changeDoctorOffice(@PathVariable UUID doctorId,
            @RequestParam int officeNumber) {
        String message = doctorService.changeDoctorOffice(doctorId, officeNumber);
        if (message.equals("The doctor with that id does not exist") ||
                message.equals("The office with that office number does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }
        if (message.equals("That office is taken by other doctor")) {
            return new ResponseEntity<>(message, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(message, HttpStatus.OK);
    }
    //Search doctors by name
    
    // Part 2 D3: Search doctors by name
    @GetMapping(value = "/search",produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> searchDoctorsByName(@RequestParam String name) {
        List<Doctor> doctors = doctorService.searchDoctorsByName(name);
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }

    //Part2 Bonus 2 Doctor workload
     @GetMapping(value = "/workload",produces = MediaType.APPLICATION_JSON_VALUE)

     public ResponseEntity<?> getDoctorWorkload(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date start, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date end) {
         List<Object[]> doctorWorkload = doctorService.getDoctorWorkload(start, end);
         return new ResponseEntity<>(doctorWorkload, HttpStatus.OK);
     }

   


}
