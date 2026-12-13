package com.goat.HireHub.education.dto;

import java.time.LocalDate;

public interface EducationSummaryResponse {
      Long getEducationId();
      String getInstitutionName();
      String getDegreeType();
      String getFieldOfStudy();
      LocalDate getStartDate();
      LocalDate getEndDate();
}
