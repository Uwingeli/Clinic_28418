package kigali.clinic.rw.repository;

import java.util.UUID;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Patient;


@Repository 
public interface PatientRepository extends JpaRepository<Patient, UUID>{
    
    //Quest4A1
    List<Patient> findByLastName(String lastName); 
    
    
}
