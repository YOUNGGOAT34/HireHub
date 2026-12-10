package com.goat.HireHub.profile;

import com.goat.HireHub.education.dto.EducationResponse;
import com.goat.HireHub.exception.ResourceNotFoundException;
import com.goat.HireHub.experience.dto.ExperienceResponse;
import com.goat.HireHub.security.SecurityUtils;
import com.goat.HireHub.user.SearchStatus;
import com.goat.HireHub.user.User;
import com.goat.HireHub.user.UserRepository;
import org.springframework.http.ResponseEntity;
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

    public CandidateProfileService(UserRepository userRepository,SecurityUtils securityUtils,CandidateProfileRepository candidateProfileRepository){
        this.userRepository=userRepository;
        this.securityUtils=securityUtils;
        this.candidateProfileRepository=candidateProfileRepository;
    }
    //profile
    @Transactional
    public FullProfileResponse getFullProfileByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        CandidateProfile profile = user.getCandidateProfile();
        List<ExperienceResponse> expList = (profile != null)
                ? profile.getExperiences().stream().map(ExperienceResponse::from).toList() : List.of();
        List<EducationResponse> eduList = (profile != null)
                ? profile.getEducations().stream().map(EducationResponse::from).toList() : List.of();

        return new FullProfileResponse(
                user.getId(), user.getFirstName(), user.getLastName(),user.getUsername(),
                (profile != null) ? profile.getHeadline() : null,
                (profile != null) ? profile.getSummary() : null,
                (profile != null) ? profile.getSearchStatus() : null,
                expList, eduList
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
    public ProfileSummaryResponse getMyProfile() {
         Long currentUserId=securityUtils.getCurrentUser().id();
        return  candidateProfileRepository.getProfileSummary(currentUserId).
                    orElseThrow(()->new ResourceNotFoundException("user",currentUserId));
    }
}
