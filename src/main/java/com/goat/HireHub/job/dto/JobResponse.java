package com.goat.HireHub.job.dto;

import com.goat.HireHub.job.EmploymentType;
import com.goat.HireHub.job.ExperienceLevel;
import com.goat.HireHub.job.Job;
import com.goat.HireHub.job.WorkplaceType;

import java.math.BigDecimal;
import java.time.Instant;

public record JobResponse(
                          Long id,
                          String title,
                          String description,
                          BigDecimal salary,
                          Long companyId,
                          String companyName,
                          String location,
                          EmploymentType employmentType,
                          ExperienceLevel experienceLevel,
                          WorkplaceType workPlaceType,
                          String url,
                          Instant createdAt
                          ) {
     public static JobResponse from(Job job){
           return new JobResponse(
                   job.getId(),
                   job.getTitle(),
                   job.getDescription(),
                   job.getSalary(),
                   job.getCompany().getId(),
                   job.getCompany().getName(),
                   job.getLocation(),
                   job.getEmploymentType(),
                   job.getExperienceLevel(),
                   job.getWorkPlaceType(),
                   job.getUrl(),
                   job.getCreatedAt()
           );
     }
}
