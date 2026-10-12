package kigali.clinic.rw.repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;

import kigali.clinic.rw.domain.Patient;


@Repository 
public interface PatientRepository extends JpaRepository<Patient, UUID>{
    
    //Quest4A1
    List<Patient> findByLastNameIgnoreCaseOrderByFirstNameAsc(String lastName); 
    //Quest5A4
    @Query("SELECT DISTINCT a.patient FROM Appointment a WHERE a.doctor.id = :doctorId")
    List<Patient> findPatientsByDoctorId(@Param("doctorId") UUID doctorId);
    //Quest6C2
    @Query("SELECT p FROM Patient p JOIN p.appointments a GROUP BY p HAVING COUNT(a) >= :min ORDER BY COUNT(a) DESC")
    List<Patient> findFrequentPatients(@Param ("min") long min);

    Optional<Patient> findBySsNumber(String ssNumber);
}
