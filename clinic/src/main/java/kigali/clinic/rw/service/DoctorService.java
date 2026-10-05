package kigali.clinic.rw.service;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;


import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.OfficeRepository;

@Service 
public class DoctorService {

    @Autowired 
    private DoctorRepository doctorRepo;


    @Autowired 
    private OfficeRepository officeRepo;

    public String saveDoctor(Doctor doctor, int officeNUmber) {
        
    if (doctor.getOfficeNumber() != null) {
        Office foundOffice = officeRepo.findByOfficeNumber(doctor.getOfficeNumber())
            .orElse(null);
        doctor.setOffice(foundOffice);
    
    }
        doctorRepo.save(doctor);
        return "Doctor saved successfully";
    }
    public List<Doctor> getAllDoctors(){
        return doctorRepo.findAll();
    }
    public Doctor getDoctorById(UUID id){
        return doctorRepo.findById(id).orElse(null);
    
    }
    //get doctor by specialization Quest5B1
    public List<Doctor> getDoctorBySpecialization(String specializationName){
        return doctorRepo.findBySpecializationIgnoreCase(specializationName);
    }
    //Quest5B2 get doctors without office sorted by last name
    public List<Doctor> getDoctorsWithoutOffice(){
        return doctorRepo.findDoctorsWithoutOffice();
    }

    public String updateDoctor(UUID id, Doctor updatedDoctor){

    Optional<Doctor> existingDoctor = doctorRepo.findById(id);

    if (existingDoctor.isEmpty()) {
        return "No doctor found with id " + id;
    }

    Doctor doctorToUpdate = existingDoctor.get();
    doctorToUpdate.setFirstName(updatedDoctor.getFirstName());
    doctorToUpdate.setLastName(updatedDoctor.getLastName());
    doctorToUpdate.setDateOfBirth(updatedDoctor.getDateOfBirth());

    if (updatedDoctor.getOfficeNumber() != null) {
        Office foundOffice = officeRepo.findByOfficeNumber(updatedDoctor.getOfficeNumber())
            .orElse(null);
        doctorToUpdate.setOffice(foundOffice);
    
    }

    doctorRepo.save(doctorToUpdate);

    return "updated successfully";
    }

    public String deleteDoctor(UUID id){

        if (doctorRepo.existsById(id)) {
            doctorRepo.deleteById(id);
            return "Doctor deleted successfully";
        } else {
            return "No doctor found with id " + id;
        }
    }


}

            