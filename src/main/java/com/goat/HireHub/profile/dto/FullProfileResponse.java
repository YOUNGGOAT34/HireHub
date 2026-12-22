package com.goat.HireHub.profile.dto;

import com.goat.HireHub.education.dto.EducationSummaryResponse;
import com.goat.HireHub.experience.dto.ExperienceSummaryResponse;
import com.goat.HireHub.skill.dto.SkillResponse;

import java.util.List;

public record FullProfileResponse(
        ProfileSummaryResponse summary,
        List<SkillResponse> skills,
        List<ExperienceSummaryResponse> experience,
        List<EducationSummaryResponse> education,
        boolean ownProfile
) {}
