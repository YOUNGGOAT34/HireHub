package com.goat.HireHub.education;

import com.goat.HireHub.education.dto.EducationSummaryResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EducationRepository extends JpaRepository<Education, Long> {
    List<Education> findByCandidateProfileId(Long profileId);
    @Query(
             value= """
                    SELECT education_id AS educationId,
                           institution_name AS institutionName,
                           degree_type AS degreeType,
                           field_of_study AS fieldOfStudy,
                           start_date AS startDate,
                           end_date AS endDate
                    FROM educations
                    WHERE profile_id= :profileId
         """,
            nativeQuery = true
    )
    List<EducationSummaryResponse> getProfileEducation(@Param("profileId")Long profileId);
    @Query(
            value= """
                    WITH inserted_education AS(
                                INSERT INTO educations(
                                            profile_id,
                                            institution_name,
                                            degree_type,
                                            field_of_study,
                                             start_date,
                                             end_date
                                )
                              VALUES( :profileId, :institutionName, :degreeType, :fieldOfStudy,
                                        :startDate, :endDate
                                        )
                              RETURNING education_id,
                                        profile_id,
                                        institution_name,
                                        degree_type,
                                        field_of_study,
                                        start_date,
                                        end_date
                             )
                             SELECT education_id AS educationId,
                                    institution_name AS institutionName,
                                    degree_type AS degreeType,
                                    field_of_study AS fieldOfStudy,
                                    start_date AS startDate,
                                    end_date AS endDate
                             FROM inserted_education
         """,
            nativeQuery = true
    )
    EducationSummaryResponse addEducation(
            @Param("profileId")Long profileId,
            @Param("institutionName")String institution_name,
            @Param("degreeType")String degreeType,
            @Param("fieldOfStudy")String fieldOfStudy,
            @Param("startDate")LocalDate startDate,
            @Param("endDate")LocalDate endDate
            );
    @Query(
             value= """
                    WITH target AS (
                                     SELECT education_id
                                     FROM educations
                                     WHERE profile_id= :profileId
                                            AND education_id= :educationId
                               ),
                    updated AS(
                                   UPDATE educations e
                                          SET institution_name= :institutionName,
                                              degree_type= :degreeType,
                                              field_of_study= :fieldOfStudy,
                                              start_date= :startDate,
                                              end_date= :endDate
                                          FROM target t
                                          WHERE e.education_id=t.education_id
                                                     AND(
                                                        institution_name IS DISTINCT FROM :institutionName
                                                        OR degree_type IS DISTINCT FROM :degreeType
                                                        OR field_of_study IS DISTINCT FROM :fieldOfStudy
                                                        OR start_date IS DISTINCT FROM :startDate
                                                        OR end_date IS DISTINCT FROM :endDate
                                                     )
                                   RETURNING 1
                               )
                    SELECT COALESCE((SELECT 1 FROM updated),0)
                    FROM target
           """,
            nativeQuery = true
    )
    Optional<Integer> updateEducation(@Param("profileId")Long profileId,
                            @Param("educationId")Long educationId,
                            @Param("institutionName")String institutionName,
                            @Param("degreeType")String degreeType,
                            @Param("fieldOfStudy")String fieldOfStudy,
                            @Param("startDate")LocalDate startDate,
                            @Param("endDate")LocalDate endDate
                            );
    @Modifying
     @Query(value= """
               DELETE FROM educations
               WHERE education_id= :educationId
               AND profile_id= :profileId
           """,
             nativeQuery = true
           )
    int deleteEducation(@Param("profileId")Long profileId,@Param("educationId")Long educationId);
}