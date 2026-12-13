package com.goat.HireHub.experience;

import com.goat.HireHub.experience.dto.ExperienceSummaryResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExperienceRepository extends JpaRepository<Experience,Long> {

    @Query(
            value = """
                  WITH inserted_experience AS (INSERT INTO experiences(profile_id,job_title,company_name_raw,location,start_date,end_date,is_current,description)
                    VALUES( :profileId, :jobTitle, :company, :location, :startDate, :endDate, :isCurrent, :description)
                    RETURNING experience_id,
                                job_title,
                                company_name_raw,
                                start_date,
                                location,
                                end_date,
                                is_current,
                                description
                    )
                      SELECT    experience_id AS experienceId,
                                job_title As jobTitle,
                                company_name_raw AS companyName,
                                location AS location,
                                start_date AS startDate,
                                end_date AS endDate,
                                is_current AS isCurrent
                      FROM inserted_experience
                  """,
            nativeQuery = true
    )
    Optional<ExperienceSummaryResponse> addExperience(@Param("profileId")Long profileId,
                                                      @Param("jobTitle")String jobTitle,
                                                      @Param("company")String company,
                                                      @Param("location")String location,
                                                      @Param("startDate") LocalDate startDate,
                                                      @Param("endDate") LocalDate endDate,
                                                      @Param("isCurrent")Boolean isCurrent,
                                                      @Param("description")String description
                                               );
       @Query(value= """
                    SELECT
                          experience_id AS experienceId,
                          job_title AS jobTitle,
                          company_name_raw AS companyName,
                          location AS location,
                          start_date AS startDate,
                          end_date AS endDate,
                          is_current AS isCurrent
                    FROM experiences
                    WHERE profile_id= :profileId
                    ORDER BY is_current DESC,start_date DESC
             """,
       nativeQuery = true)
        List<ExperienceSummaryResponse> getExperienceSummariesForProfile(@Param("profileId")Long profileId);
       @Query(
                value= """
                        SELECT description
                        FROM experiences
                        WHERE experience_id= :experienceId
                        """,
               nativeQuery = true
       )
       Optional<String> getDescription(@Param("experienceId")Long experienceId);

       @Query(
                value= """
                        WITH target AS(
                                      SELECT experience_id
                                      FROM experiences
                                      WHERE experience_id= :experienceId
                                            AND profile_id= :profileId
                                            ),
                        updated AS(
                                UPDATE experiences e
                                SET job_title= :jobTitle,
                                    description= :description,
                                    company_name_raw= :companyName,
                                    location= :location,
                                    start_date= :startDate,
                                    end_date= :endDate,
                                    is_current= :isCurrent
                                FROM target t
                                WHERE e.experience_id= t.experience_id
                                      AND(
                                               e.job_title IS DISTINCT FROM :jobTitle
                                               OR e.description IS DISTINCT FROM :description
                                               OR e.company_name_raw IS DISTINCT FROM :companyName
                                               OR e.location IS DISTINCT FROM :location
                                               OR e.start_date IS DISTINCT FROM :startDate
                                                OR e.end_date IS DISTINCT FROM :endDate
                                                OR e.is_current IS DISTINCT FROM :isCurrent
                                                          )
                                        RETURNING 1
                                                    )
                                SELECT COALESCE((SELECT 1 FROM UPDATED),0)
                                FROM target
                    """,
                nativeQuery = true
       )
       Optional<Integer> updateExperience(
                            @Param("experienceId")Long experienceId,
                            @Param("profileId")Long profileId,
                            @Param("jobTitle")String jobTitle,
                            @Param("description")String description,
                            @Param("companyName")String companyName,
                            @Param("location")String location,
                            @Param("startDate")LocalDate startDate,
                            @Param("endDate")LocalDate endDate,
                            @Param("isCurrent")Boolean isCurrent
                );

       @Modifying
       @Query(
                value= """
                       DELETE FROM experiences
                       WHERE experience_id= :experienceId
                             AND profile_id= :profileId
           """,
               nativeQuery = true
       )
       int deleteExperience(@Param("experienceId")Long experienceId,@Param("profileId")Long profileId);
}



