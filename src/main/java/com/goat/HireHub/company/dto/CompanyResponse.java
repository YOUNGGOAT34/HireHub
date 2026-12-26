package com.goat.HireHub.company.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.goat.HireHub.company.Company;
import com.goat.HireHub.company.Industry;

public record CompanyResponse(
        Long id,
        String name,
        String tagline,
        Industry industry,
        String location,
        @JsonProperty("openJobs")int openJobsCount,
        int employeesCount,
        String description) {
    public static CompanyResponse from(Company c) {
        return new CompanyResponse(
                c.getId(),
                c.getName(),
                c.getTagline(),
                c.getIndustry(),
                c.getLocation(),
                c.getOpenJobsCount(),
                c.getEmployeesCount(),
                c.getDescription());
    }
}