package kigali.clinic.rw.service;

import java.util.Optional;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.repository.OfficeRepository;

@Service 
public class OfficeService {
    

     @Autowired 
   private OfficeRepository officeRepo;

   public String saveOffice(Office office){
      if(officeRepo.findByOfficeNumber(office.getOfficeNumber()).isPresent()){
        return "Office with number "+office.getOfficeNumber()+" already exists";
      }
      officeRepo.save(office);
      return "saved successfully";
   }
   public List<Office> getAllOffices(){
       return officeRepo.findAll();
   }
   public Office getOfficeByOfficeNumber(int officeNumber){
       Optional<Office> foundoffice = officeRepo.findByOfficeNumber(officeNumber);
       if(foundoffice.isPresent()){
           return foundoffice.get();
           
       }
        return null;
   }

   public String updateOffice(int officeNumber, Office updateOffice){
       Optional<Office> existingOffice = officeRepo.findByOfficeNumber(officeNumber);

       if(existingOffice.isEmpty()){
           return "Office with that number "+officeNumber+" not found";
       }
        Office officeToUpdate = existingOffice.get();
        officeToUpdate.setName(updateOffice.getName());
        officeToUpdate.setOfficeNumber(updateOffice.getOfficeNumber());
        officeRepo.save(officeToUpdate);
        return "Office with number "+officeNumber+" updated successfully";
   }

   public String deleteOneOffice(int officeNumber){

    Optional<Office> getOneOffice = officeRepo.findByOfficeNumber(officeNumber);

        if (getOneOffice.isPresent()) {
            officeRepo.deleteById(getOneOffice.get().getId());
             return "Office with number " + officeNumber + " deleted successfully";
        } else {
             return "we don't have office with that office Number " + officeNumber;
        }
    }
    //6C3 Busiest Office
    public Object[] getBusiestOffice() {
        List<Object[]> busiestOffices = officeRepo.findBusiestOffice();
        if (busiestOffices.isEmpty()) {
            return null; 
        }
        return busiestOffices.get(0); 
    }


    public List<Office> getFreeOffices() {
        return officeRepo.findFreeOffices();
    }

}
