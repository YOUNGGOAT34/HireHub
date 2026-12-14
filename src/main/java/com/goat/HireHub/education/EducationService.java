package com.goat.HireHub.education;

import com.goat.HireHub.education.dto.EducationRequest;
import com.goat.HireHub.education.dto.EducationResponse;
import com.goat.HireHub.education.dto.EducationSummaryResponse;
import com.goat.HireHub.exception.BadRequestException;
import com.goat.HireHub.exception.ConflictException;
import com.goat.HireHub.exception.ResourceNotFoundException;
import com.goat.HireHub.security.dto.AuthenticatedUser;
import com.goat.HireHub.security.SecurityUtils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import com.goat.HireHub.profile.CandidateProfile;
import com.goat.HireHub.profile.CandidateProfileService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EducationService {
    private final SecurityUtils securityUtils;
    private final EducationRepository educationRepository;
    public EducationService(EducationRepository educationRepository,SecurityUtils securityUtils){
         this.educationRepository=educationRepository;
         this.securityUtils=securityUtils;

    }

    //education
    @Transactional
    public EducationSummaryResponse addEducation(EducationRequest request) {
        Long loggedInUserId =getCurrentUser().id();
        LocalDate startDate=request.startDate();
        LocalDate endDate=request.endDate();
        if (startDate !=null && endDate !=null && endDate.isBefore(startDate)){
            throw new BadRequestException("the end date cannot be earlier than the start date");
        }
        try{
            return educationRepository.addEducation(
                    loggedInUserId,
                    request.institutionName(),
                    request.degreeType(),
                    request.fieldOfStudy(),
                    startDate,
                    startDate
            );
        }catch(DataIntegrityViolationException ex){
             throwDataIntegrityViolationException(ex);
             throw ex;
        }

    }

    @Transactional
    public List<EducationResponse> getAllEducationsById(Long id){

        return educationRepository.findByCandidateProfileId(id).stream()
                .sorted((a,b)->b.getStartDate().compareTo(a.getStartDate()))
                .map(EducationResponse::from)
                .toList();
    }

    @Transactional
    public void updateEducation(Long educationId, EducationRequest request) {
         Long loggedInUser=getCurrentUser().id();
         try{
              int updatedRows=educationRepository.updateEducation(
                          loggedInUser,educationId,
                          request.institutionName(),
                          request.degreeType(),
                      request.fieldOfStudy(),
                      request.startDate(),
                      request.endDate()
              ).orElseThrow(
                      ()->new ResourceNotFoundException("education",educationId)
              );
         }catch(DataIntegrityViolationException e){
              throwDataIntegrityViolationException(e);
         }
    }


    @Transactional
    public void deleteEducation(Long educationId) {
        Long currentUserId=securityUtils.getCurrentUser().id();
        int affectedRows=educationRepository.deleteEducation(currentUserId,educationId);
        if(affectedRows==0){
             throw new ResourceNotFoundException("education",educationId);
        }
    }

//    private static Education getEducation(EducationRequest request, CandidateProfile profile) {
//        Education education = new Education();
//        education.setInstitutionName(request.institutionName());
//        education.setDegreeType(request.degreeType());
//        education.setFieldOfStudy(request.fieldOfStudy());
//        education.setStartDate(request.startDate());
//        education.setEndDate(request.endDate());
//        education.setCurrent(request.isCurrent());
//        education.setActivitiesAndSocieties(request.activitiesAndSocieties());
//        education.setCandidateProfile(profile);
//        return education;
//    }

    private void throwDataIntegrityViolationException(DataIntegrityViolationException e) {
        String constraint = (e.getCause() instanceof ConstraintViolationException cve)
                ? cve.getConstraintName()
                : null;
        String rootMessage = e.getMostSpecificCause().getMessage();

        if ((constraint != null && constraint.contains("uq_educations_no_duplicates")) ||
                (rootMessage != null && rootMessage.contains("uq_educations_no_duplicates"))) {
            throw new ConflictException("This education already exists on your profile");
        }
        throw e;
    }

    private AuthenticatedUser getCurrentUser(){
        return securityUtils.getCurrentUser();
    }
}
