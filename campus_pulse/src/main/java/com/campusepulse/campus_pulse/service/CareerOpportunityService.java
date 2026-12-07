
package com.campusepulse.campus_pulse.service;

import com.campusepulse.campus_pulse.dto.CareerOpportunityRequest;
import com.campusepulse.campus_pulse.entity.CareerOpportunity;
import com.campusepulse.campus_pulse.repository.CareerOpportunityRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CareerOpportunityService {

    private final CareerOpportunityRepository repository;
    private final NotificationService notificationService;

    public CareerOpportunityService(
            CareerOpportunityRepository repository,
            NotificationService notificationService) {

        this.repository = repository;
        this.notificationService = notificationService;
    }

    public CareerOpportunity publishOpportunity(CareerOpportunityRequest request) {
        CareerOpportunity opportunity = new CareerOpportunity();

        opportunity.setTitle(request.getTitle());
        opportunity.setDescription(request.getDescription());
        opportunity.setIndustrySector(request.getIndustrySector());
        opportunity.setJobType(request.getJobType());
        opportunity.setApplicableMajors(request.getApplicableMajors());
        opportunity.setPublishedAt(LocalDateTime.now());

        CareerOpportunity savedOpportunity = repository.save(opportunity);

        notificationService.sendTargetedNotification(
                List.of(
                        savedOpportunity.getIndustrySector(),
                        savedOpportunity.getJobType()
                ),
                "New career opportunity: " + savedOpportunity.getTitle(),
                false
        );

        return savedOpportunity;
    }

    public List<CareerOpportunity> getAllOpportunities() {
        return repository.findAllByOrderByPublishedAtDesc();
    }

    public List<CareerOpportunity> getByIndustrySector(String industrySector) {
        return repository.findByIndustrySectorIgnoreCase(industrySector);
    }

    public List<CareerOpportunity> getByJobType(String jobType) {
        return repository.findByJobTypeIgnoreCase(jobType);
    }
}
