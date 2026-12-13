package com.goat.HireHub.experience;

import com.goat.HireHub.exception.BadRequestException;
import com.goat.HireHub.exception.ConflictException;
import com.goat.HireHub.exception.ResourceNotFoundException;
import com.goat.HireHub.profile.CandidateProfileRepository;
import com.goat.HireHub.security.SecurityUtils;
import com.goat.HireHub.experience.dto.ExperienceRequest;
import com.goat.HireHub.experience.dto.ExperienceSummaryResponse;
import jakarta.validation.constraints.Positive;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.hibernate.exception.ConstraintViolationException;

import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class ExperienceService {

    private final ExperienceRepository experienceRepository;
    private final SecurityUtils securityUtils;
    private final CandidateProfileRepository candidateProfileRepository;
//    private final CandidateProfileService candidateProfileService;


    public ExperienceService(ExperienceRepository experienceRepository, SecurityUtils securityUtils, CandidateProfileRepository candidateProfileRepository){
         this.experienceRepository=experienceRepository;
         this.securityUtils=securityUtils;
//         this.candidateProfileService=candidateProfileService;
        this.candidateProfileRepository = candidateProfileRepository;
    }


    @Transactional
    public ExperienceSummaryResponse addExperience(ExperienceRequest request){
        Long userId=securityUtils.getCurrentUser().id();
        Boolean isCurrent=request.isCurrent();
        LocalDate endDate=request.endDate();
        LocalDate startDate=request.startDate();
        Long companyId= request.companyId();;
        String companyName=request.companyName();
        if(isCurrent!=null && isCurrent && endDate!=null){
            throw new BadRequestException("an experience marked as current cannot have an end date");
        }

        if(isCurrent!=null && !isCurrent && endDate==null){
            throw new BadRequestException("a past experience must include an end date");
        }

        if (startDate !=null && endDate !=null && endDate.isBefore(startDate)){
            throw new BadRequestException("the end date cannot be earlier than the start date");
        }

        if (companyId==null && companyName==null){
            throw new BadRequestException("both company name and company id cannot be null");
        }
        try {
            return experienceRepository.addExperience(userId,
                            request.jobTitle(),
                            companyName,
                            request.location(),
                            startDate,
                            endDate,
                            isCurrent,
                            request.description()
                    )
                    .orElseThrow(() -> new ResourceNotFoundException("profile", userId));

        }catch(DataIntegrityViolationException e){
              throwDataIntegrityViolationException(e);
              throw e;
        }
    }

    public String getExperienceDescriptionById(Long experienceId){
            return experienceRepository.getDescription(experienceId).
                     orElseThrow(()->new ResourceNotFoundException("experience",experienceId));
    }

//    @Transactional
//    public void deleteExperienceById(Long id){
//        Experience experience= authorizeExperienceAction(id,"delete");
//        experienceRepository.delete(experience);
//    }

    @Transactional
    public void updateExperience(Long experienceId, ExperienceRequest request){
            Long currentUserId=securityUtils.getCurrentUser().id();
            try{
                int updatedRows=experienceRepository.updateExperience(experienceId,
                        currentUserId,
                        request.jobTitle(),
                        request.description(),
                        request.companyName(),
                        request.location(),
                        request.startDate(),
                        request.endDate(),
                        request.isCurrent()
                         )
                        .orElseThrow(()->new ResourceNotFoundException("experience",experienceId));
            }catch(DataIntegrityViolationException e){
                 throwDataIntegrityViolationException(e);
            }
    }

    @Transactional
    public void deleteExperienceById(Long experienceId) {
            Long currentUserId=securityUtils.getCurrentUser().id();
            if(experienceRepository.deleteExperience(experienceId,currentUserId)==0){
                   throw new ResourceNotFoundException("experience",experienceId);
            }
    }

    private Experience findOrThrow(Long experienceId){
        return experienceRepository.findById(experienceId)
                .orElseThrow(()->new ResourceNotFoundException("experience",experienceId));
    }

    private void throwDataIntegrityViolationException(DataIntegrityViolationException e) {
        String constraint = (e.getCause() instanceof ConstraintViolationException cve)
                ? cve.getConstraintName()
                : null;
        String rootMessage = e.getMostSpecificCause().getMessage();

        if ((constraint != null && constraint.contains("uq_experiences_no_duplicates")) ||
                (rootMessage != null && rootMessage.contains("uq_experiences_no_duplicates"))) {
            throw new ConflictException("This experience already exists on your profile");
        }

        throw e;
    }


}
