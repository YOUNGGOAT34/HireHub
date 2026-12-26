package com.goat.HireHub.job.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.goat.HireHub.job.requirement.dto.JobRequirementsResponse;

public record JobDetailResponse(
         @JsonUnwrapped JobResponse job,
         @JsonUnwrapped JobRequirementsResponse requirements
) {
}
