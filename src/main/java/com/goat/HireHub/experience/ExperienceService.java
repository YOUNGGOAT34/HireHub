package com.goat.HireHub.experience;

import com.goat.HireHub.exception.ResourceNotFoundException;
import com.goat.HireHub.security.SecurityUtils;
import com.goat.HireHub.experience.dto.ExperienceRequest;
import com.goat.HireHub.experience.dto.ExperienceSummaryResponse;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
@Transactional(readOnly = true)
public class ExperienceService {

    private final ExperienceRepository experienceRepository;
    private final SecurityUtils securityUtils;
//    private final CandidateProfileService candidateProfileService;


    public ExperienceService(ExperienceRepository experienceRepository,SecurityUtils securityUtils){
         this.experienceRepository=experienceRepository;
         this.securityUtils=securityUtils;
//         this.candidateProfileService=candidateProfileService;
    }


    @Transactional
    public ExperienceSummaryResponse addExperience(ExperienceRequest request){
        Long userId=securityUtils.getCurrentUser().id();
         return experienceRepository.addExperience(userId,
                 request.jobTitle(),
                 request.companyName(),
                 request.location(),
                 request.startDate(),
                 request.endDate(),
                 request.isCurrent(),
                 request.description()
         )
                 .orElseThrow(()-> new ResourceNotFoundException("profile",userId));
    }


    @Transactional
    public void deleteExperienceById(Long id){
        Experience experience= authorizeExperienceAction(id,"delete");
        experienceRepository.delete(experience);
    }

//    @Transactional
//    public ExperienceSummaryResponse updateExperience(Long id, ExperienceRequest request){
//        Experience savedExperience= authorizeExperienceAction(id,"update");
//        savedExperience.setJobTitle(request.jobTitle());
//        savedExperience.setCurrent(request.isCurrent());
//        savedExperience.setStartDate(request.startDate());
//        savedExperience.setEndDate(request.endDate());
//        savedExperience.setCompanyNameRaw(request.companyName());
//        savedExperience.setDescription(request.description());
//
//        return ExperienceSummaryResponse.from(savedExperience);
//
//    }

    private Experience authorizeExperienceAction(Long id, String action){
        Experience experience=findOrThrow(id);
        Long loggedInUserId=securityUtils.getCurrentUser().id();
//        CandidateProfile profile=candidateProfileService.getOrCreateCandidateProfile(loggedInUserId);
//
//        if (profile== null || !profile.getId().equals(experience.getCandidateProfile().getId())) {
//            throw new AccessDeniedException(
//                    "You do not have permission to " + action + " this experience record.");
//        }

        return experience;
    }


    private Experience findOrThrow(Long experienceId){
        return experienceRepository.findById(experienceId)
                .orElseThrow(()->new ResourceNotFoundException("experience",experienceId));
    }
}
