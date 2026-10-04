package kigali.clinic.rw.service;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.PatientRepository;

@Service 
public class PatientService {

    @Autowired 
    private PatientRepository patientRepo;

    public String savePatient(Patient patient) {
        patientRepo.save(patient);
        return "Patient saved successfully";
    }

    public List<Patient> getAllPatients(){
        return patientRepo.findAll();                                
    }

    
    public Patient getPatientById(UUID id){
        return patientRepo.findById(id).orElse(null);               

    }
    //Quest4A1 get by lastname
    public List<Patient> getPatientByLastName(String lastName){
        return patientRepo.findByLastName(lastName);                
    } 

    public String updatePatient(UUID id, Patient updatedPatient){

        Optional<Patient> existingPatient = patientRepo.findById(id);
        if (existingPatient.isEmpty()) {
            return "No patient found with id " + id;
        }

        Patient patientToUpdate = existingPatient.get();              
        patientToUpdate.setFirstName(updatedPatient.getFirstName());
        patientToUpdate.setLastName(updatedPatient.getLastName());
        patientToUpdate.setDateOfBirth(updatedPatient.getDateOfBirth());

        patientRepo.save(patientToUpdate);                            
        return "updated successfully";
    }

    // DELETE
    public String deletePatient(UUID id){
        if (patientRepo.existsById(id)) {                             
            patientRepo.deleteById(id);
            return "Patient deleted successfully";
        } else {
            return "No patient found with id " + id;
        }
    }

    
}
