package kigali.clinic.rw.controller;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.service.DashboardService;

@RestController 
@RequestMapping (value = "/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    // Part 2 D4: Clinic dashboard summary
    @GetMapping(value = "/summary", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getDashboardSummary() {

        Map<String, Long> summary =dashboardService.getDashboardSummary();
        return new ResponseEntity<>(summary, HttpStatus.OK);
    }
    
}
