package com.goat.HireHub.profile.dto;

import com.goat.HireHub.experience.dto.ExperienceResponse;
import com.goat.HireHub.skill.dto.SkillResponse;
import com.goat.HireHub.user.SearchStatus;
import com.goat.HireHub.education.dto.EducationResponse;

import java.util.List;

public record FullProfileResponse(
        ProfileSummaryResponse summary,
        List<SkillResponse> skills
) {}
