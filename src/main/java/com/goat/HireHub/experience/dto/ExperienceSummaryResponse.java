package com.goat.HireHub.experience.dto;

import java.time.LocalDate;

public interface ExperienceSummaryResponse {
     Long getExperienceId();
     String getJobTitle();
     String getCompanyName();
     String getLocation();
     LocalDate getStartDate();
     LocalDate getEndDate();
     Boolean getIsCurrent();
}
