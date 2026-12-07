
package com.campusepulse.campus_pulse.repository;

import com.campusepulse.campus_pulse.entity.CareerOpportunity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CareerOpportunityRepository
        extends JpaRepository<CareerOpportunity, UUID> {

    List<CareerOpportunity> findAllByOrderByPublishedAtDesc();

    List<CareerOpportunity> findByIndustrySectorIgnoreCase(String industrySector);

    List<CareerOpportunity> findByJobTypeIgnoreCase(String jobType);
}
