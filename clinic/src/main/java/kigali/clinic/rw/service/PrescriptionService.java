
package kigali.clinic.rw.service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    // Part2 C1
    public String savePrescription(Prescription prescription, UUID appointmentId) {

        Optional<Appointment> existing = appointmentRepo.findById(appointmentId);

        if (existing.isEmpty()) {
            return "The appointment with that id does not exist";
        }

        Appointment appointment = existing.get();

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            return "Prescriptions are only for COMPLETED appointments";
        }

        prescription.setAppointment(appointment);
        prescription.setIssuedDate(Date.valueOf(LocalDate.now()));

        prescriptionRepo.save(prescription);

        return "Prescription saved successfully";
    }

    // Part2 C2: Get prescriptions by appointment
    public List<Prescription> getPrescriptionsByAppointment(
            Appointment appointment) {

        return prescriptionRepo.findByAppointment(appointment);
    }

    // Part2 C3: Get prescription history by patient ssNumber
    public List<Prescription> getPatientPrescriptionHistory(
            String ssNumber) {

        return prescriptionRepo.findByPatientSsNumber(ssNumber);
    }

    // Part2 C4: Update prescription
    public String updatePrescription(UUID id, Prescription updatedPrescription) {

        Optional<Prescription> existing =
                prescriptionRepo.findById(id);

        if (existing.isEmpty()) {
            return "The prescription with that id does not exist";
        }

        Prescription prescription = existing.get();

        prescription.setMedicineName(updatedPrescription.getMedicineName());
        prescription.setDosage(updatedPrescription.getDosage());
        prescription.setDurationDays(updatedPrescription.getDurationDays());

        prescriptionRepo.save(prescription);

        return "Prescription updated successfully";
    }

    // Part2 C4: Delete prescription
    public String deletePrescription(UUID id) {

        Optional<Prescription> existing = prescriptionRepo.findById(id);

        if (existing.isEmpty()) {
            return "The prescription with that id doesn't exist";
        }

        prescriptionRepo.delete(existing.get());

        return "Prescription deleted successfully";
    }
    // Bonus 1: Most prescribed medicines
    public List<Object[]> getMostPrescribedMedicines() {
        return prescriptionRepo.findMostPrescribedMedicines();
    }
}

