package com.goat.HireHub.experience;

import com.goat.HireHub.experience.dto.ExperienceSummaryResponse;
import org.springframework.data.jpa.repository.JpaRepository;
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
}
