package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.OfficeRepository;
import kigali.clinic.rw.repository.PatientRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service 
public class DashboardService {
    @Autowired
    private PatientRepository patientRepo;

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private OfficeRepository officeRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    @Autowired
    private PrescriptionRepository prescriptionRepo;

    // Part 2 D4: Get Clinic Dashboard Summary
    public Map<String, Long> getDashboardSummary() {

        Map<String, Long> summary = new LinkedHashMap<>();

        Date today = Date.valueOf(LocalDate.now());

        summary.put("patients", patientRepo.count());

        summary.put("doctors", doctorRepo.count());

        summary.put("freeOffices", officeRepo.countByDoctorIsNull());

        summary.put("appointmentsToday", appointmentRepo.countByAppointmentDate(today));

        summary.put("scheduled", appointmentRepo.countByStatus(AppointmentStatus.SCHEDULED));

        summary.put("prescriptions", prescriptionRepo.count());

        return summary;
    }
    
}
