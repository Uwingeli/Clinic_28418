package kigali.clinic.rw.service;

import java.util.List;
import java.util.UUID;
import java.util.Optional;
import java.sql.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.SpecializationRepository;
import org.springframework.transaction.annotation.Transactional;


import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.OfficeRepository;
import kigali.clinic.rw.repository.AppointmentRepository;

@Service 
public class DoctorService {

    @Autowired 
    private DoctorRepository doctorRepo;


    @Autowired 
    private OfficeRepository officeRepo;

    @Autowired
    private SpecializationRepository specializationRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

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



    @Transactional
    public String addSpecialization(UUID doctorId, UUID specializationId) {
        Optional<Doctor> foundDoctor = doctorRepo.findById(doctorId);
        if (foundDoctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Specialization> foundSpecialization = specializationRepo.findById(specializationId);
        if (foundSpecialization.isEmpty()) {
            return "That specialization does not exist";
        }
        Doctor doctor = foundDoctor.get();
        Specialization specialization = foundSpecialization.get();
        if (doctor.getSpecializations().contains(specialization)) {
            return "The doctor already has that specialization";
        }
        doctor.getSpecializations().add(specialization);
        doctorRepo.save(doctor);
        return "Specialization added to the doctor";
    }

    @Transactional
    public String removeSpecialization(UUID doctorId, UUID specializationId) {
        Optional<Doctor> foundDoctor = doctorRepo.findById(doctorId);
        if (foundDoctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Specialization> foundSpecialization = specializationRepo.findById(specializationId);
        if (foundSpecialization.isEmpty()) {
            return "That specialization does not exist";
        }
        Doctor doctor = foundDoctor.get();
        Specialization specialization = foundSpecialization.get();
        if (!doctor.getSpecializations().contains(specialization)) {
            return "The doctor does not have that specialization";
        }
        doctor.getSpecializations().remove(specialization);
        doctorRepo.save(doctor);
        return "Specialization removed from the doctor";
    }

    @Transactional
    public String changeDoctorOffice(UUID doctorId, int officeNumber) {
        Optional<Doctor> foundDoctor = doctorRepo.findById(doctorId);
        if (foundDoctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Office> foundOffice = officeRepo.findByOfficeNumber(officeNumber);
        if (foundOffice.isEmpty()) {
            return "The office with that office number does not exist";
        }
        if (doctorRepo.existsByOfficeAndIdNot(foundOffice.get(), doctorId)) {
            return "That office is taken by other doctor";
        }
        Doctor doctor = foundDoctor.get();
        doctor.setOffice(foundOffice.get());
        doctorRepo.save(doctor);
        return "Office changed successfully";
    }
    //Returning doctor's appointments, with no cancelled one
    public List<Appointment> getDoctorAgenda(UUID doctorId, Date date) {
        Optional<Doctor> existingDoctor = doctorRepo.findById(doctorId);

        if (existingDoctor.isEmpty()) {
            return null;
        }

        return appointmentRepo.findByDoctorAndAppointmentDateAndStatusNot(existingDoctor.get(), date, AppointmentStatus.CANCELLED);
    }   
    
    // Part 2 D3: Search doctors by name
    public List<Doctor> searchDoctorsByName(String name) {
        return doctorRepo.searchDoctorsByName(name);
    }
    // Part 2 Bonus 2: Doctor workload
    
    // Part 2 Bonus 2: Get doctor workload
    public List<Object[]> getDoctorWorkload(Date start, Date end) {

        return appointmentRepo.findDoctorWorkload( start, end, AppointmentStatus.COMPLETED);
    }
            



}
