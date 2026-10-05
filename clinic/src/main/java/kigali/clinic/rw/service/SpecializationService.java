package kigali.clinic.rw.service;

import java.util.List;
import java.util.UUID;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.repository.SpecializationRepository;
import kigali.clinic.rw.domain.Specialization;

@Service 

public class SpecializationService {

    @Autowired 
    private SpecializationRepository specializationRepo;

    public String saveSpecialization(Specialization specialization) {

        specializationRepo.save(specialization);
        return "Specialization saved successfully";
    }

    public List<Specialization> getAllSpecializations() {
        return specializationRepo.findAll();
    }
    public Specialization getSpecializationById(UUID id) {
        return specializationRepo.findById(id).orElse(null);
    }
    //Specialization without doctors
    public List<Specialization> getUnusedSpecializations() {
        return specializationRepo.findUnusedSpecializations();
    }
    

    public String updateSpecialization(UUID id, Specialization updatedSpecialization) {
        Optional<Specialization> existingSpecialization = specializationRepo.findById(id);

        if (existingSpecialization.isEmpty()) {
            return "No specialization found with id " + id;
        }
        Specialization specializationToUpdate = existingSpecialization.get();
        specializationToUpdate.setName(updatedSpecialization.getName());
        specializationRepo.save(specializationToUpdate);
        return "updated successfully";
    }
    public String deleteSpecialization(UUID id) {
        if (specializationRepo.existsById(id)) {
            specializationRepo.deleteById(id);
            return "Specialization deleted successfully";
        } else {
            return "No specialization found with id " + id;
        }
    }

}
