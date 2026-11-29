package kigali.clinic.rw.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.service.OfficeService;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController 
@RequestMapping (value = "/api/offices")
@CrossOrigin(origins = "http://localhost:5173")
public class OfficeController {
  
    @Autowired 
    private OfficeService officeService;

    
     @PostMapping(value="/save", consumes = MediaType.APPLICATION_JSON_VALUE, 
        produces = MediaType.APPLICATION_JSON_VALUE
     )
    public ResponseEntity<?> saveOffice(@RequestBody Office office){
        
      String returnedMessage =  officeService.saveOffice(office);
        return new ResponseEntity<>(returnedMessage,HttpStatus.CREATED );
    }

    @GetMapping(value="/find/all", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAllOffices(){
        List<Office> offices = officeService.getAllOffices();
        return new ResponseEntity<>(offices,HttpStatus.OK);
    }
    @GetMapping (value="/find/{officeNumber}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getOfficeByNumber(@PathVariable int officeNumber){
        Office office = officeService.getOfficeByOfficeNumber(officeNumber);

        if(office == null){
            return new ResponseEntity<>("Office with number "+officeNumber+" not found",HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(office,HttpStatus.OK);
    }
    @PutMapping (value = "/update/{officeNumber}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateOffice(@PathVariable int officeNumber, @RequestBody Office office){
        String returnedMessage = officeService.updateOffice(officeNumber, office);
        return new ResponseEntity<>(returnedMessage,HttpStatus.OK); 
    }
    @DeleteMapping (value = "/delete/{officeNumber}")
    public ResponseEntity<?> deleteOffice(@PathVariable int officeNumber){
        String returnedMessage = officeService.deleteOneOffice(officeNumber);
        return new ResponseEntity<>(returnedMessage,HttpStatus.OK);
    }

    //6C3 Busiest Office
    @GetMapping (value="/busiest", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getBusiestOffice() {
        Object[] busiestOffice = officeService.getBusiestOffice();

        if (busiestOffice == null) {
            return new ResponseEntity<>("No appointments yet", HttpStatus.OK);
        }
        return new ResponseEntity<>(busiestOffice, HttpStatus.OK);
        
    }

    //Free office Q3(Part2)
    @GetMapping("/free")
    public ResponseEntity<?> getFreeOffices() {
        List<Office> offices = officeService.getFreeOffices();
        return new ResponseEntity<>(offices, HttpStatus.OK);
    }



}
