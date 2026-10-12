package kigali.clinic.rw.repository;

import java.util.UUID;
import java.util.List;
import java.time.LocalDate;
import java.sql.Date;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;


import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Patient;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByPatientId(UUID patient);
    List<Appointment> findByDoctorId(UUID doctor);
    boolean existsByDoctorAndAppointmentDateAndStatusNot(Doctor doctor, Date appointmentDate, AppointmentStatus status);
    boolean existsByDoctorAndAppointmentDateAndStatusNotAndIdNot(Doctor doctor, Date appointmentDate, AppointmentStatus status, UUID id);
    List<Appointment> findByPatientAndAppointmentDateAndStatusNot(Patient patient, Date appointmentDate, AppointmentStatus status);
    List<Appointment> findByStatusOrderByAppointmentDateAsc(AppointmentStatus status);
    List<Appointment> findByAppointmentDateBetweenOrderByAppointmentDateAsc(Date start, Date end);

    @Query("SELECT a.status, COUNT(a) FROM Appointment a GROUP BY a.status")
    List<Object[]> countAppointmentsByStatus();

    @Modifying 
    @Query("UPDATE Appointment a SET a.status = kigali.clinic.rw.domain.AppointmentStatus.CANCELLED WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date AND a.status <> kigali.clinic.rw.domain.AppointmentStatus.COMPLETED")
    int cancelDoctorAppointmentsForDay(@Param("doctorId") UUID doctorId, @Param("date") Date date);
    @Modifying
    @Query("DELETE FROM Appointment a WHERE a.status = kigali.clinic.rw.domain.AppointmentStatus.CANCELLED AND a.appointmentDate < :date")
    int deleteCancelledBefore(@Param("date") Date date);

    List<Appointment> findByDoctorAndAppointmentsDateAndStatusNot(Doctor doctor, Date appointmentDate, AppointmentStatus status);

    List<Appointment> findByPatientAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(Patient patient, Date appintmentDate, List<AppointmentStatus> statuses);
    
    long countByAppointmentDate(Date appointmentDate);
    long countByStatus(AppointmentStatus status);
}