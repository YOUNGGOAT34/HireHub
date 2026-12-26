package com.goat.HireHub.job.requirement;

import com.goat.HireHub.company.Role;
import com.goat.HireHub.job.requirement.dto.JobRequirementResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface JobRequirementsRepository extends JpaRepository<JobRequirement,Long> {
    List<JobRequirement> findByJobIdOrderByDisplayOrderAsc(Long id);

    @Query(
             value= """
                     SELECT jr.id,jr.requirementType,jr.content
                     FROM Job j
                     LEFT JOIN JobRequirement jr ON jr.job.id=j.id
                     WHERE j.id= :jobId
                     ORDER BY jr.displayOrder ASC
                """
    )
    List<JobRequirementResponse> findByIdAndJobId(@Param("jobId")Long jobId);
    @Query(
            value = """
                    SELECT m.role
                    FROM company_memberships m
                    LEFT JOIN jobs j ON j.company_id=m.company_id
                    WHERE j.job_id= :job_id AND m.user_id= :user_id
                    """,
            nativeQuery = true
    )
    Optional<Role> findRoleForJob(@Param("job_id")Long jobId,@Param("user_id")Long userId);
    @Query(value = """
            SELECT coalesce(max(r.display_order),0)+1
            FROM job_requirements r
            WHERE  r.job_id= :job_id AND r.requirement_type= :requirement_type
            """,
    nativeQuery = true)
    int nextPosition(@Param("job_id")Long jobId, @Param("requirement_type")String type);
    @Modifying(flushAutomatically = true)
    @Query(value = """
             UPDATE job_requirements
             SET display_order=display_order+1
             WHERE job_id= :job_id
                    AND requirement_type= :type
                    AND display_order>= :starting_position
            """,
            nativeQuery = true
      )
    void shiftPositionDownForPost(@Param("job_id")Long jobId, @Param("type")String type, @Param("starting_position")Integer startingPosition);
    @Modifying(flushAutomatically = true)
    @Query(value= """
              UPDATE job_requirements
              SET display_order=CASE
                    WHEN display_order= :oldPosition THEN :newPosition
                    WHEN :oldPosition> :newPosition THEN display_order+1
                    ELSE display_order-1
              END
              WHERE job_id= :jobId 
                    AND requirement_type= :type 
                    AND display_order BETWEEN LEAST( :newPosition, :oldPosition) 
                    AND GREATEST( :oldPosition, :newPosition)
            """,
    nativeQuery = true)
    void shiftPositionForPositionPatchOrPut(@Param("jobId")Long jobId, @Param("newPosition")Integer newPosition, @Param("oldPosition")Integer oldPosition, @Param("type")String type);
    @Modifying(flushAutomatically = true)
    @Query(value = """
             UPDATE job_requirements
             SET display_order=display_order-1
             WHERE job_id= :jobId AND requirement_type= :type AND display_order> :position
            """,
            nativeQuery = true
    )
    void shiftPositionForRequirementPatchOrPutOrDelete(@Param("jobId")Long jobId,
                                                       @Param("type")String type,
                                                       @Param("position") Integer position
                                          );

    @Modifying
    @Query(
            value = """
             UPDATE jobs
             SET skills_stale_since=null,skills_failures=0
             where job_id= :id and skills_stale_since= :seen
             """,
            nativeQuery = true
    )
    int clearStale(@Param("id")Long id, @Param("seen") Instant seen);
    @Modifying
    @Query(value=
            """
            UPDATE jobs 
            SET skills_failures = skills_failures + 1 
            WHERE job_id = :id
            """
            ,nativeQuery = true
    )
    void recordFailure(@Param("id") Long id);
    @Query(
            value=
                    """
                    SELECT j.job_id from jobs j
                    WHERE j.skills_stale_since is NOT NULL
                      AND j.skills_stale_since < :cutoff
                      AND j.skills_failures < 5
                    order by j.skills_stale_since
                    """,
            nativeQuery = true
    )
    List<Long> findDueForExtraction(@Param("cutoff") Instant cutoff, Pageable pageable);

    @Modifying
    @Query(value=
            """
               UPDATE jobs 
               SET skills_stale_since = :now, skills_stale_since = 0 
               WHERE job_id = :id
              """,
            nativeQuery = true
    )
    void markSkillsStale(@Param("id") Long id, @Param("now") Instant now);
    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM JobRequirement r WHERE r.job.id= :jobId")
    void deleteAllByJobId(@Param("jobId")Long jobId);
}
