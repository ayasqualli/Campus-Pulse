
package com.campusepulse.campus_pulse.dto;

import jakarta.validation.constraints.NotBlank;

public class CareerOpportunityRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Industry sector is required")
    private String industrySector;

    @NotBlank(message = "Job type is required")
    private String jobType;

    @NotBlank(message = "Applicable majors are required")
    private String applicableMajors;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIndustrySector() {
        return industrySector;
    }

    public void setIndustrySector(String industrySector) {
        this.industrySector = industrySector;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public String getApplicableMajors() {
        return applicableMajors;
    }

    public void setApplicableMajors(String applicableMajors) {
        this.applicableMajors = applicableMajors;
    }
}
