package com.goat.HireHub.feed;

import com.goat.HireHub.feed.dto.SkillBreakDown;
import com.goat.HireHub.feed.dto.UserFeed;
import com.goat.HireHub.job.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserFeedRepository extends JpaRepository<Job, Long> {
    @Query(value= """
            with my_skills As(
                select * from profile_skills where profile_id= :profileId
            ),
            matches AS(
              select js.job_id,count(*) AS matched
              from job_skills js
              join my_skills ms on ms.skill_id=js.skill_id
              group by js.job_id
            ),
            top_jobs AS(
                      SELECT m.job_id,
                             m.matched,
                             m.matched::numeric / j.required_skills_count AS score
                      FROM matches m
                      JOIN jobs j ON j.job_id=m.job_id
                      WHERE j.required_skills_count>0
                      ORDER BY score DESC,m.matched DESC,j.job_id ASC
                      FETCH FIRST 11 ROWS ONLY
                )
            SELECT
                j.job_id AS id,
                j.job_title AS title,
                j.salary AS jobSalary,
                j.location AS location,
                j.company_id AS companyId,
                j.created_at AS createdAt,
                j.experience_level AS experienceLevel,
                j.workplace_type AS workPlaceType,
                j.employment_type AS employmentType,
                c.company_name AS companyName,
                tj.matched::numeric/ NULLIF(j.required_skills_count,0) AS score
           
            FROM top_jobs tj
            JOIN jobs j ON j.job_id=tj.job_id
            LEFT JOIN companies c ON c.company_id=j.company_id
            ORDER BY score DESC,tj.matched DESC,j.job_id ASC
            """,
            nativeQuery = true)
    Slice<UserFeed> getRecommendedJobs(
            Pageable pageable,
            @Param("profileId")
            Long profileId);

    @Query(value= """
             with my_skills AS(
                 select skill_id from profile_skills where profile_id= :profileId
             )
             SELECT
                     js.job_id as jobId,
                     COALESCE(STRING_AGG(CASE WHEN ms.skill_id IS NOT NULL THEN s.skill_name END,','),'') As matching,
                     COALESCE(STRING_AGG(CASE WHEN ms.skill_id IS NULL THEN s.skill_name END,','),'') As missing
            
             from job_skills as js
             join skills s on s.skill_id=js.skill_id
             left join my_skills ms on ms.skill_id=s.skill_id
             where js.job_id in (:jobIds)
             group by js.job_id;
            """,nativeQuery = true)
    List<SkillBreakDown> getSkillBreakdown(
            @Param("jobIds") List<Long> jobIds,
            @Param("profileId") Long profileId);
}
