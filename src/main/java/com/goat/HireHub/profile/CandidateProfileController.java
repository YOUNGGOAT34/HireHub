package com.goat.HireHub.profile;

import com.goat.HireHub.experience.ExperienceService;
import com.goat.HireHub.profile.dto.FullProfileResponse;
import com.goat.HireHub.profile.dto.ProfileSummaryResponse;
import com.goat.HireHub.profile.dto.ProfileSummaryUpdateRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@Validated
public class CandidateProfileController {

    private final CandidateProfileService candidateProfileService;
    private final ExperienceService experienceService;

    public CandidateProfileController(CandidateProfileService candidateProfileService, ExperienceService experienceService){
         this.candidateProfileService=candidateProfileService;
        this.experienceService = experienceService;
    }
    @GetMapping("/{id}/profile")
    public ResponseEntity<FullProfileResponse> getPublicProfile(
            @PathVariable @Positive(message = "Id must be greater than zero") Long id) {
        return ResponseEntity.ok(candidateProfileService.getFullProfileByUserId(id));
    }
    @GetMapping("/me/profile")
     public ResponseEntity<FullProfileResponse> getMyProfile(){
             Long currentUserId=candidateProfileService.getCurrentUserId();
             return ResponseEntity.ok(candidateProfileService.getFullProfileByUserId(currentUserId));
    }

    @GetMapping("/profile/{profileId}")
    public ResponseEntity<FullProfileResponse> getProfileById(
            @PathVariable @Positive(message="profile id must be greater than zero")Long profileId
    ){
        return ResponseEntity.ok(candidateProfileService.getFullProfileByUserId(profileId));
    }

    @GetMapping("/profile/experiences/{experienceId}/description")
    public ResponseEntity<String> getExperienceDescription(@PathVariable @Positive(message = "experience id must be greater than zero") Long experienceId){
         return ResponseEntity.ok(experienceService.getExperienceDescriptionById(experienceId));
    }
    @PutMapping("/me/profile")
    public ResponseEntity<Void> updateMyProfile(
            @RequestBody @Valid ProfileSummaryUpdateRequest request) {
        candidateProfileService.updateMainProfile(request);
        return ResponseEntity.noContent().build();
    }
}
