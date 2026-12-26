package com.goat.HireHub.company.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.goat.HireHub.company.Company;
import com.goat.HireHub.company.Industry;

public record CompanyResponseSummary(Long id,
                                     String name,
                                     String tagline,
                                     Industry industry,
                                     String location,
                                     @JsonProperty("openJobs")int openJobsCount){
    public static CompanyResponseSummary from(Company company) {

           return new CompanyResponseSummary(
                   company.getId(),
                   company.getName(),
                   company.getTagline(),
                   company.getIndustry(),
                   company.getLocation(),
                   company.getOpenJobsCount()
           );
    }
}
