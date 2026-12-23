package com.goat.HireHub.feed.dto;

import com.goat.HireHub.job.EmploymentType;
import com.goat.HireHub.job.ExperienceLevel;
import com.goat.HireHub.job.WorkplaceType;

import java.math.BigDecimal;
import java.time.Instant;

public interface UserFeed {
    Long getId();
    String getTitle();
    BigDecimal getJobSalary();
    Long getCompanyId();
    String getCompanyName();
    String getLocation();
    String getUrl();
    Long getMatched();
    Long getRequired();
    Double getScore();
    Instant getCreatedAt();
    ExperienceLevel getExperienceLevel();
    WorkplaceType getWorkplaceType();
    EmploymentType getEmploymentType();
}
