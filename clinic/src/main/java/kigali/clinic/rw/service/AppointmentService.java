package kigali.clinic.rw.service;

import java.util.List;
import java.time.LocalDate;
import java.sql.Date;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.domain.AppointmentStatus;

import kigali.clinic.rw.repository.PrescriptionRepository;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.PatientRepository;
import jakarta.transaction.Transactional;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private PrescriptionRepository prescriptionRepo;

    public String saveAppointment(Appointment appointment){

        if (appointment.getPatientId() != null) {
            Patient foundPatient = patientRepo.findById(appointment.getPatientId())
                .orElse(null);
                if (foundPatient != null && appointment.getAppointmentDate() != null) {
                    List<Appointment> existingAppointments = appointmentRepo.findByPatientAndAppointmentDateAndStatusNot(foundPatient, appointment.getAppointmentDate(), AppointmentStatus.CANCELLED);
                    if (!existingAppointments.isEmpty()) {
                        return "Patient " + foundPatient.getFirstName() + " " + foundPatient.getLastName() + " already has an appointment on " + appointment.getAppointmentDate() + ". Please choose a different date or patient.";
                    }
                }
            appointment.setPatient(foundPatient);
        }

        if (appointment.getDoctorId() != null) {
            Doctor foundDoctor = doctorRepo.findById(appointment.getDoctorId())
                .orElse(null);
            if (foundDoctor != null && appointment.getAppointmentDate() != null) {
                boolean booked = appointmentRepo.existsByDoctorAndAppointmentDateAndStatusNot(foundDoctor, appointment.getAppointmentDate(), AppointmentStatus.CANCELLED);
                if (booked) {
                    return "Doctor is already booked on that date";
                }
            }
            appointment.setDoctor(foundDoctor);

            // Part 2 Safe booking
            if(appointment.getAppointmentDate() == null || appointment.getAppointmentDate().toLocalDate().isBefore(LocalDate.now())){
                return "Appointment can't be in past must be today or future";
            }
            appointment.setStatus(AppointmentStatus.SCHEDULED);
        }

        appointmentRepo.save(appointment);

        return "saved successfully";
    }
    //Part2 QB2 to change appointment status
    public String changeAppointmentStatus(UUID id, AppointmentStatus newStatus) {
        Optional<Appointment> existingAppointment = appointmentRepo.findById(id);
        if (existingAppointment.isEmpty()) {
            return "No appointment found with id " + id;
        }
        Appointment appointment = existingAppointment.get();
        AppointmentStatus currentStatus = appointment.getStatus();
        boolean allowed = (currentStatus == AppointmentStatus.SCHEDULED && (newStatus == AppointmentStatus.CONFIRMED || newStatus == AppointmentStatus.CANCELLED)) || (currentStatus == AppointmentStatus.CONFIRMED && (newStatus == AppointmentStatus.COMPLETED || newStatus == AppointmentStatus.CANCELLED));

        if (!allowed) {
            return "Cant change status from " + currentStatus + " to " + newStatus;
        }
        appointment.setStatus(newStatus);
        appointmentRepo.save(appointment);
       
        return "Appointmnent have been updated successfully";
    } 
    
    //Part2 QB3 to reschedule appointment
    public String rescheduleAppointment(UUID id, LocalDate newDate) {
        Optional<Appointment> existingAppointment = appointmentRepo.findById(id);
        if (existingAppointment.isEmpty()) {
            return "Appointment with that id " + id + " not found";
        }
        Appointment appointment = existingAppointment.get();
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            return "Cant reschedule  this completed appointment";
        }
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return "Cant reschedule  this cancelled appointment";
        }
        if (newDate == null || newDate.isBefore(LocalDate.now())) {
            return "Appointment can't be in past must be today or future";
        }
        appointment.setAppointmentDate(Date. valueOf(newDate));

    
        boolean booked = appointmentRepo.existsByDoctorAndAppointmentDateAndStatusNotAndIdNot(appointment.getDoctor(), Date.valueOf(newDate), AppointmentStatus.CANCELLED, id);
        if (booked) {
            return "Doctor is already booked on that date";
        }
        List<Appointment> patientAppointments = appointmentRepo.findByPatientAndAppointmentDateAndStatusNot(appointment.getPatient(), Date.valueOf(newDate), AppointmentStatus.CANCELLED);

        boolean patientBooked = patientAppointments.stream().anyMatch(other -> !appointment.getId().equals(other.getId()));
        if(patientBooked){
        return  "Patient  has booked an appointment on that date";
        }
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentRepo.save(appointment);
        return "Appointment rescheduled successfully";
    }

    

    public List<Appointment> getAllAppointments(){
        return appointmentRepo.findAll();
    }

    public Appointment getAppointmentById(UUID id){
        return appointmentRepo.findById(id).orElse(null);
    }
    //Quest4A2 get by appointment status
    public List<Appointment> getAppointmentByStatus(String status){
        return appointmentRepo.findByStatusOrderByAppointmentDateAsc(AppointmentStatus.valueOf(status));
    }
    //Quest4A4 get by date range
    public List<Appointment> getAppointmentByDateRange(Date start, Date end){
        return appointmentRepo.findByAppointmentDateBetweenOrderByAppointmentDateAsc(start, end);
    }
    //Q6C1 Appointment per status
    public List<Object[]> getAppointmentByStatus(){
        return appointmentRepo.countAppointmentsByStatus();
    }

    public String updateAppointment(UUID id, Appointment updatedAppointment){

        Optional<Appointment> existingAppointment = appointmentRepo.findById(id);

        if (existingAppointment.isEmpty()) {
            return "No appointment found with id " + id;
        }
    

        Appointment appointmentToUpdate = existingAppointment.get();
        appointmentToUpdate.setReason(updatedAppointment.getReason());
        appointmentToUpdate.setStatus(updatedAppointment.getStatus());

        if (updatedAppointment.getPatientId() != null) {
            Patient foundPatient = patientRepo.findById(updatedAppointment.getPatientId())
                .orElse(null);
                if (foundPatient != null && updatedAppointment.getAppointmentDate() != null) {
                    List<Appointment> existingAppointments = appointmentRepo.findByPatientAndAppointmentDateAndStatusNot(foundPatient, updatedAppointment.getAppointmentDate(), AppointmentStatus.CANCELLED);

                    boolean conflict = existingAppointments.stream()
                        .anyMatch(existing -> !existing.getId().equals(id));

                    if (conflict) {
                        return "Patient " + foundPatient.getFirstName() + " " + foundPatient.getLastName() + " already has an appointment on " + updatedAppointment.getAppointmentDate() + ". Please choose a different date or patient.";
                    }
                }
            appointmentToUpdate.setPatient(foundPatient);
        }

        if (updatedAppointment.getDoctorId() != null) {
            Doctor foundDoctor = doctorRepo.findById(updatedAppointment.getDoctorId())
                .orElse(null);
                if (foundDoctor != null && updatedAppointment.getAppointmentDate() != null) {
                    boolean conflict = appointmentRepo.existsByDoctorAndAppointmentDateAndStatusNotAndIdNot(foundDoctor, updatedAppointment.getAppointmentDate(), AppointmentStatus.CANCELLED, id);

                    if (conflict) {
                        return "Dr." + foundDoctor.getFirstName() + " " + foundDoctor.getLastName() + " already has an appointment on " + updatedAppointment.getAppointmentDate() + ". Please choose a different date or doctor.";
                    }
                }
            appointmentToUpdate.setDoctor(foundDoctor);
        }

        appointmentRepo.save(appointmentToUpdate);

        return "updated successfully";
    }

    public String deleteAppointment(UUID id){
        Optional<Appointment> existingAppointment = appointmentRepo.findById(id);

        if (existingAppointment.isEmpty()) {
            return "No appointment found with id " + id;
        }
        Appointment appointment = existingAppointment.get();

        //Part2 We have to add condition to prottect appointments that have prescriptions
        boolean hasPrescriptions = prescriptionRepo.existsByAppointment(appointment);

        if (hasPrescriptions) {
            return "This Appointment has prescriptions. Please delete prescriptions first.";
        }
        appointmentRepo.delete(appointment);
        return " Appointmentment deleted successfully";

    }
    //Absent doctor
    @Transactional
    public int cancelDoctorAppointmentsForDay(UUID doctorId, Date date) {
        return appointmentRepo.cancelDoctorAppointmentsForDay(doctorId, date);
    }
    //Bonus1 return page of appointment
    public Page<Appointment> getAppointmentsPage(Pageable pageable) {
        return appointmentRepo.findAll(pageable);
    }
    //Bonus2 delete cancelled appointments
    @Transactional
    public int deleteCancelledBefore(Date date) {
        return appointmentRepo.deleteCancelledBefore(date);

    }
}
