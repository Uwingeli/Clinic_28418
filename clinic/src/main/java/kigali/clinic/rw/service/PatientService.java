package kigali.clinic.rw.service;

import java.util.UUID;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.sql.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.PatientRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.AppointmentRepository;

@Service 
public class PatientService {

    @Autowired 
    private PatientRepository patientRepo;

    @Autowired 
    private DoctorRepository doctorRepo;

    @Autowired 
    private AppointmentRepository appointmentRepo;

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
        return patientRepo.findByLastNameIgnoreCaseOrderByFirstNameAsc(lastName);                
    } 
    //Quest5A4 get patients by doctor id
    public List<Patient> getPatientsByDoctor(UUID doctorId) {
        if(!doctorRepo.existsById(doctorId)){
            return null;
        }
        return patientRepo.findPatientsByDoctorId(doctorId);
    }
    //Quest6C2 get frequent min and max patients
    public List<Patient> getFrequentPatients(long min){
        return patientRepo.findFrequentPatients(min);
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
    //Part 2 C3
    
    // Part 2 D2: Get upcoming appointments of a patient
    public List<Appointment> getUpcomingAppointments(String ssNumber) {
        Optional<Patient> existingPatient = patientRepo.findBySsNumber(ssNumber);

        if (existingPatient.isEmpty()) {
            return null;
        }
        Date today = Date.valueOf(LocalDate.now());
        List<AppointmentStatus> statuses = Arrays.asList(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED);

        return appointmentRepo.findByPatientAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(existingPatient.get(),today,statuses);
    }


    
}
