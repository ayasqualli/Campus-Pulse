
package com.campusepulse.campus_pulse.controller;

import com.campusepulse.campus_pulse.dto.CareerOpportunityRequest;
import com.campusepulse.campus_pulse.entity.CareerOpportunity;
import com.campusepulse.campus_pulse.service.CareerOpportunityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/career-opportunities")
public class CareerOpportunityController {

    private final CareerOpportunityService service;

    public CareerOpportunityController(CareerOpportunityService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CareerOpportunity> publishOpportunity(
            @Valid @RequestBody CareerOpportunityRequest request) {

        CareerOpportunity opportunity = service.publishOpportunity(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(opportunity);
    }

    @GetMapping
    public ResponseEntity<List<CareerOpportunity>> getAllOpportunities() {
        return ResponseEntity.ok(service.getAllOpportunities());
    }

    @GetMapping("/industry/{industrySector}")
    public ResponseEntity<List<CareerOpportunity>> getByIndustry(
            @PathVariable String industrySector) {

        return ResponseEntity.ok(service.getByIndustrySector(industrySector));
    }

    @GetMapping("/job-type/{jobType}")
    public ResponseEntity<List<CareerOpportunity>> getByJobType(
            @PathVariable String jobType) {

        return ResponseEntity.ok(service.getByJobType(jobType));
    }
}
