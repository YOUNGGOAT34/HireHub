package com.goat.HireHub.profile;

import com.goat.HireHub.education.EducationRepository;
import com.goat.HireHub.education.dto.EducationSummaryResponse;
import com.goat.HireHub.exception.ResourceNotFoundException;
import com.goat.HireHub.experience.ExperienceRepository;
import com.goat.HireHub.experience.ExperienceService;
import com.goat.HireHub.experience.dto.ExperienceSummaryResponse;
import com.goat.HireHub.security.SecurityUtils;
import com.goat.HireHub.skill.dto.SkillResponse;
import com.goat.HireHub.user.SearchStatus;
import com.goat.HireHub.user.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import com.goat.HireHub.profile.dto.FullProfileResponse;
import com.goat.HireHub.profile.dto.ProfileSummaryResponse;
import com.goat.HireHub.profile.dto.ProfileSummaryUpdateRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CandidateProfileService {
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;
    private final CandidateProfileRepository candidateProfileRepository;
    private final ExperienceRepository experienceRepository;
    private final EducationRepository educationRepository;

    public CandidateProfileService(UserRepository userRepository, SecurityUtils securityUtils, CandidateProfileRepository candidateProfileRepository, ExperienceRepository experienceRepository, EducationRepository educationRepository){
        this.userRepository=userRepository;
        this.securityUtils=securityUtils;
        this.candidateProfileRepository=candidateProfileRepository;
        this.experienceRepository = experienceRepository;
        this.educationRepository = educationRepository;
    }
    //profile
    @Transactional
    public FullProfileResponse getFullProfileByUserId() {
        Long currentUserId=securityUtils.getCurrentUser().id();
        ProfileSummaryResponse summary=getMyProfile(currentUserId);
        List<SkillResponse> skills=candidateProfileRepository.getUserSkills(currentUserId);
        List<ExperienceSummaryResponse> experience=experienceRepository.getExperienceSummariesForProfile(currentUserId);
        List<EducationSummaryResponse> education=educationRepository.getProfileEducation(currentUserId);
        return new FullProfileResponse(
                summary,skills,experience,education
        );
    }
    @Transactional
    public void updateMainProfile(ProfileSummaryUpdateRequest request) {
        Long loggedInUserId = securityUtils.getCurrentUser().id();
        int updatedRows=candidateProfileRepository.updateProfile(
                                   loggedInUserId,
                                   request.headline(),
                                   request.searchStatus().name(),
                                   request.summary());
        if(updatedRows==0){
             throw new ResourceNotFoundException("candidate profile not found",loggedInUserId);
        }
    }
        @Transactional
        public CandidateProfile getOrCreateCandidateProfile(Long userId) {
            return candidateProfileRepository.findById(userId)
                    .orElseGet(() -> {
                        CandidateProfile p = new CandidateProfile();
                        p.setUser(userRepository.getReferenceById(userId));
                        p.setSearchStatus(SearchStatus.ACTIVELY_LOOKING);
                        p.setHeadline("Software Professional");
                        return candidateProfileRepository.save(p);
                    });
        }
     @Transactional(readOnly = true)
    public ProfileSummaryResponse getMyProfile(Long currentUserId) {
        return  candidateProfileRepository.getProfileSummary(currentUserId).
                    orElseThrow(()->new ResourceNotFoundException("user",currentUserId));
    }
}
