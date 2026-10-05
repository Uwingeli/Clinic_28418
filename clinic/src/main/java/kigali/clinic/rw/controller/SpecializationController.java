package kigali.clinic.rw.controller;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

import kigali.clinic.rw.service.SpecializationService;
import kigali.clinic.rw.domain.Specialization;



@RestController 
@RequestMapping(value = "/api/specialization")

public class SpecializationController {
    
    @Autowired
    private SpecializationService specializationService;
    
    @PostMapping(value= "/save", consumes = MediaType.APPLICATION_JSON_VALUE, 
        produces = MediaType.APPLICATION_JSON_VALUE
    )

    public ResponseEntity<?> saveSpecialization(@RequestBody Specialization specialization){
        
        String returnedMessage = specializationService.saveSpecialization(specialization);
        return new ResponseEntity<>(returnedMessage, HttpStatus.CREATED);

    }
    @GetMapping( value= "/find/All", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAllSpecializations() {
        List<Specialization> specializations = specializationService.getAllSpecializations();
        return new ResponseEntity<>(specializations, HttpStatus.OK);
    }
    @GetMapping( value= "/find/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getSpecializationById(@PathVariable UUID id) {
        Specialization specialization = specializationService.getSpecializationById(id);
        return new ResponseEntity<>(specialization, HttpStatus.OK);

    }
    //Quest5B3 get specialization without doctors
    @GetMapping (value = "/find/unused", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getUnusedSpecializations() {
        List<Specialization> specializations = specializationService.getUnusedSpecializations();
        if (specializations.isEmpty()) {
            return new ResponseEntity<>("No unused specializations found", HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(specializations, HttpStatus.OK);
    }

    @PutMapping( value= "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateSpecialization(@PathVariable UUID id, @RequestBody Specialization specialization){
        String returnedMessage = specializationService.updateSpecialization(id, specialization);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }
    @DeleteMapping (value= "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> deleteSpecialization(@PathVariable UUID id){
        String returnedMessage = specializationService.deleteSpecialization(id);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }


}
