package kigali.clinic.rw.controller;

import java.util.List;
import java.util.UUID;
import java.util.Date;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;



import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.service.AppointmentService;

@RestController 
@RequestMapping (value = "/api/appointment")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping(value = "/save",consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> saveAppointment(@RequestBody Appointment appointment){
        String returnedMessage = appointmentService.saveAppointment(appointment);
        return new ResponseEntity<>(returnedMessage, HttpStatus.CREATED);
    }

    @GetMapping (value = "/find/all", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAllAppointments(){
        List<Appointment> appointments = appointmentService.getAllAppointments();
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }
    @GetMapping (value = "/find/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAppointmentById(@PathVariable UUID id){
        Appointment appointment = appointmentService.getAppointmentById(id);
        if(appointment == null){
            return new ResponseEntity<>("Appointment with id "+id+" not found",HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(appointment, HttpStatus.OK);
    }
    //Quest4A2 get by appointment status
    @GetMapping (value = "/find/status/{status}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAppointmentByStatus(@PathVariable String status){
        List<Appointment> appointments = appointmentService.getAppointmentByStatus(status);
        if (appointments.isEmpty()) {
            return new ResponseEntity<>("No appointments found with status " + status, HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }
    //Quest4A4 get by date range
    @GetMapping (value = "/find/daterange/{start}/{end}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAppointmentByDateRange(@PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date start, @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") Date end){
        List<Appointment> appointments = appointmentService.getAppointmentByDateRange(start, end);
        if (appointments.isEmpty()) {
            return new ResponseEntity<>("No appointments found with date range " + start + " to " + end, HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }
    //Q6C1 Appointment per status
    @GetMapping (value = "/find/stats/bystatus", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAppointmentStatsByStatus() {
        List<Object[]> appointments = appointmentService.getAppointmentByStatus();
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }

    @PutMapping (value = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateAppointment(@PathVariable UUID id, @RequestBody Appointment appointment){
        String returnedMessage = appointmentService.updateAppointment(id, appointment);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    @DeleteMapping (value = "/delete/{id}")
    public ResponseEntity<?> deleteAppointment(@PathVariable UUID id){
        String returnedMessage = appointmentService.deleteAppointment(id);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }
    //Absent doctor
    @PatchMapping("/cancel-day")
    public ResponseEntity<?> cancelDoctorAppointmentsForDay(@RequestParam UUID doctorId, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {

    int cancelled = appointmentService.cancelDoctorAppointmentsForDay(doctorId, date);

    return new ResponseEntity<>(cancelled + " appointments cancelled", HttpStatus.OK);
    }

    //Bonus1 return page of appointment
    @GetMapping (value = "/find/page", produces = MediaType.APPLICATION_JSON_VALUE)
     
    public ResponseEntity<Page<Appointment>> getAppintmentsPage(@RequestParam int page, @RequestParam int size, @RequestParam String sort) {
        String[] sortParts = sort.split(",");

        String field = sortParts[0];
        Sort.Direction direction = Sort.Direction.fromString(sortParts[1]);

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, field));

        Page<Appointment> appointments = appointmentService.getAppointmentsPage(pageable);

        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }
    //Bonus2 delete cancelled appointments
    @DeleteMapping (value = "/delete/cancelled")
    public ResponseEntity<?> deleteCancelledBefore(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        int deletedCancelled = appointmentService.deleteCancelledBefore(date);
        return new ResponseEntity<>(deletedCancelled + " cancelled appointments deleted", HttpStatus.OK);
    }
    
    
}
