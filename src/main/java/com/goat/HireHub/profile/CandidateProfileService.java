package com.goat.HireHub.profile;

import com.goat.HireHub.education.EducationRepository;
import com.goat.HireHub.education.dto.EducationSummaryResponse;
import com.goat.HireHub.exception.ResourceNotFoundException;
import com.goat.HireHub.experience.ExperienceRepository;
import com.goat.HireHub.experience.dto.ExperienceSummaryResponse;
import com.goat.HireHub.security.SecurityUtils;
import com.goat.HireHub.skill.dto.SkillResponse;
import org.springframework.transaction.annotation.Transactional;
import com.goat.HireHub.profile.dto.FullProfileResponse;
import com.goat.HireHub.profile.dto.ProfileSummaryResponse;
import com.goat.HireHub.profile.dto.ProfileSummaryUpdateRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CandidateProfileService {
    private final SecurityUtils securityUtils;
    private final CandidateProfileRepository candidateProfileRepository;
    private final ExperienceRepository experienceRepository;
    private final EducationRepository educationRepository;

    public CandidateProfileService(SecurityUtils securityUtils, CandidateProfileRepository candidateProfileRepository, ExperienceRepository experienceRepository, EducationRepository educationRepository){
        this.securityUtils=securityUtils;
        this.candidateProfileRepository=candidateProfileRepository;
        this.experienceRepository = experienceRepository;
        this.educationRepository = educationRepository;
    }
    //profile
    @Transactional
    public FullProfileResponse getFullProfileByUserId(Long userId) {
        ProfileSummaryResponse summary= getProfile(userId);
        List<SkillResponse> skills=candidateProfileRepository.getUserSkills(userId);
        List<ExperienceSummaryResponse> experience=experienceRepository.getExperienceSummariesForProfile(userId);
        List<EducationSummaryResponse> education=educationRepository.getProfileEducation(userId);
        return new FullProfileResponse(
                summary,skills,experience,education,userId.equals(getCurrentUserId())
        );
    }
    @Transactional
    public void updateMainProfile(ProfileSummaryUpdateRequest request) {
        Long loggedInUserId = getCurrentUserId();
        int updatedRows=candidateProfileRepository.updateProfile(
                                   loggedInUserId,
                                   request.headline(),
                                   request.searchStatus().name(),
                                   request.summary());
        if(updatedRows==0){
             throw new ResourceNotFoundException("candidate profile not found",loggedInUserId);
        }
    }
     @Transactional(readOnly = true)
    public ProfileSummaryResponse getProfile(Long profileId) {
        return  candidateProfileRepository.getProfileSummary(profileId).
                    orElseThrow(()->new ResourceNotFoundException("user",profileId));

    }

    public Long getCurrentUserId(){
         return securityUtils.getCurrentUser().id();
    }
}
