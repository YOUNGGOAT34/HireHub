package com.goat.HireHub.profile;

import com.goat.HireHub.profile.dto.ProfileSummaryResponse;
import com.goat.HireHub.skill.dto.SkillResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CandidateProfileRepository extends JpaRepository<CandidateProfile,Long> {
        @Query(
                value= """
                         SELECT new com.goat.HireHub.profile.dto.ProfileSummaryResponse(
                                                u.id,u.firstName,u.lastName,u.username,u.email,c.headline,c.summary,c.searchStatus
                                                )
                         FROM User u INNER JOIN CandidateProfile c ON c.id=u.id WHERE u.id= :userId
                       """
        )
        Optional<ProfileSummaryResponse> getProfileSummary(@Param("userId")Long userId);
        @Modifying
        @Query(
                value= """
                    UPDATE candidate_profiles
                    SET headline= :headline,
                        search_status= :status,
                        summary= :summary
                    WHERE profile_id= :profile_id
                    AND(
                                   headline IS DISTINCT FROM :headline
                                   OR search_status IS DISTINCT FROM :status
                                   OR summary IS DISTINCT FROM :summary
                               )
                   \s
          \s""",
                nativeQuery = true
        )
        int updateProfile(@Param("profile_id")Long profile_id,@Param("headline")String headline,@Param("status")String searchStatus,@Param("summary")String summary);
        @Query(
                value= """
                          
                            SELECT s.skill_id,s.skill_name
                            FROM profile_skills ps 
                            INNER JOIN skills s ON ps.skill_id=s.skill_id
                            WHERE ps.profile_id= :profileId
                        """,
                nativeQuery = true
        )
        List<SkillResponse> getUserSkills(@Param("profileId")Long profileId);
}
