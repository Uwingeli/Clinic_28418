package kigali.clinic.rw.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.PatientRepository;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private DoctorRepository doctorRepo;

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
                List<Appointment> existingAppointments = appointmentRepo.findByDoctorAndAppointmentDateAndStatusNot(foundDoctor, appointment.getAppointmentDate(), AppointmentStatus.CANCELLED);
                if (!existingAppointments.isEmpty()) {
                    return "Dr." + foundDoctor.getFirstName() + " " + foundDoctor.getLastName() + " already has an appointment on " + appointment.getAppointmentDate() + ". Please choose a different date or doctor.";
                }
            }
            appointment.setDoctor(foundDoctor);
        }

        appointmentRepo.save(appointment);

        return "saved successfully";
    }

    public List<Appointment> getAllAppointments(){
        return appointmentRepo.findAll();
    }

    public Appointment getAppointmentById(UUID id){
        return appointmentRepo.findById(id).orElse(null);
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
                    List<Appointment> existingAppointments = appointmentRepo.findByDoctorAndAppointmentDateAndStatusNot(foundDoctor, updatedAppointment.getAppointmentDate(), AppointmentStatus.CANCELLED);

                    boolean conflict = existingAppointments.stream()
                        .anyMatch(existing -> !existing.getId().equals(id));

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

        if (appointmentRepo.existsById(id)) {
            appointmentRepo.deleteById(id);
            return "Appointment deleted successfully";
        } else {
            return "No appointment found with id " + id;
        }
    }
    
}
