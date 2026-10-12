package kigali.clinic.rw.controller;

import java.util.List;
import java.util.UUID;
import java.sql.Date;
import java.time.LocalDate;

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
import org.springframework.data.domain.Sort;



import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.service.AppointmentService;
import kigali.clinic.rw.domain.AppointmentStatus;

@RestController 
@RequestMapping (value = "/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping(value = "/save",consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> saveAppointment(@RequestBody Appointment appointment){
        String returnedMessage = appointmentService.saveAppointment(appointment);

        if (returnedMessage.equals("Appointment date can't be in past must be today or future")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.BAD_REQUEST);
        }
        if (returnedMessage.equals("Patient with that id does not exist") || returnedMessage.equals("Doctor with that id does not exist ")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }
        if (returnedMessage.equals("Doctor with this IDis already booked") || returnedMessage.equals("Patient with this IDdoesn't exist")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(returnedMessage, HttpStatus.CREATED);
    }
    // Part2 QB2 Appointment Status Change
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> changeAppointmentStatus(@PathVariable UUID id, @RequestParam AppointmentStatus status) {
        String message = appointmentService.changeAppointmentStatus(id, status);
        if (message.equals("The appointment with that id does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }
        if (message.startsWith("Cannot change status from")) {
            return new ResponseEntity<>(message, HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(message, HttpStatus.OK);
    }

    // Part2 QB3 Appointment Rescheduling
    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<?> rescheduleAppointment(@PathVariable UUID id, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate newDate) {
        String message = appointmentService.rescheduleAppointment(id, newDate);
        if (message.equals("The appointment with that id does not exist")) {
            return new ResponseEntity<>(message, HttpStatus.NOT_FOUND);
        }
        if (message.equals("Doctor is already booked on that date") ||
            message.equals("Patient is already booked on that date")) {
            return new ResponseEntity<>(message, HttpStatus.CONFLICT);
        }
        if (message.equals("Appointment date cannot be in the past") || message.contains("cannot be rescheduled")) {
            return new ResponseEntity<>(message, HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(message, HttpStatus.OK);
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
    @GetMapping (value = "/by-status", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAppointmentByStatus(@RequestParam AppointmentStatus status){
        List<Appointment> appointments = appointmentService.getAppointmentByStatus(status.name());
        if (appointments.isEmpty()) {
            return new ResponseEntity<>("No appointments found with status " + status, HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }
    //Quest4A4 get by date range
    @GetMapping (value = "/between", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAppointmentByDateRange(@RequestParam String start, @RequestParam String end){
        List<Appointment> appointments = appointmentService.getAppointmentByDateRange(Date.valueOf(java.time.LocalDate.parse(start)), Date.valueOf(java.time.LocalDate.parse(end)));
        if (appointments.isEmpty()) {
            return new ResponseEntity<>("No appointments found with that date range " + start + " to " + end, HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }
    //Q6C1 Appointment per status
    @GetMapping (value = "/stats/by-status", produces = MediaType.APPLICATION_JSON_VALUE)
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

        if (returnedMessage.equals("No appointment found with id " + id)) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.NOT_FOUND);
        }

        if(returnedMessage.equals("This Appointment has prescriptions. Please delete prescriptions first.")) {
            return new ResponseEntity<>(returnedMessage, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }
    //Absent doctor
    @PatchMapping("/cancel-day")
    public ResponseEntity<?> cancelDoctorAppointmentsForDay(@RequestParam UUID doctorId, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {

    int cancelled = appointmentService.cancelDoctorAppointmentsForDay(doctorId, date);

    return new ResponseEntity<>(cancelled + " appointments cancelled", HttpStatus.OK);
    }

    //Bonus1 return page of appointment
    @GetMapping (value = "/page", produces = MediaType.APPLICATION_JSON_VALUE)
     
    public ResponseEntity<Page<Appointment>> getAppintmentsPage(@RequestParam int page, @RequestParam int size, @RequestParam String sort) {
        String[] sortParts = sort.split(",");

        String field = sortParts[0];
        Sort.Direction direction = Sort.Direction.fromString(sortParts[1]);

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, field));

        Page<Appointment> appointments = appointmentService.getAppointmentsPage(pageable);

        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }
    //Bonus2 delete cancelled appointments
    @DeleteMapping (value = "/cancelled-before")
    public ResponseEntity<?> deleteCancelledBefore(@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        int deletedCancelled = appointmentService.deleteCancelledBefore(date);
        return new ResponseEntity<>(deletedCancelled + " appointments deleted", HttpStatus.OK);
    }
    
    
}
