package com.goat.HireHub.skill;

import com.goat.HireHub.skill.dto.SkillResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill,Long> {

    Optional<Skill> findByNameIgnoreCase(String name);
    @Query("SELECT s FROM CandidateProfile cp JOIN cp.skills s WHERE cp.id = :profileId")
    List<Skill> findAllByProfileId(@Param("profileId") Long profileId);

    @Modifying
    @Query(
            value = """
                     INSERT INTO skills(name)
                     SELECT n FROM UNNEST(CAST( :names AS text[]) AS n
                     ON CONFLICT(LOWER(name)) DO NOTHING
                    """,
            nativeQuery = true
    )
    void insertMissingSkills(@Param("names")String[] skillNames);
    @Query(
             value= """
              WITH inserted_skill AS(
                            INSERT INTO skills(skill_name)
                            VALUES(:name)
                            ON CONFLICT(LOWER(skill_name)) DO NOTHING
                            RETURNING skill_id,skill_name
                       ),
              target_skill AS(
                             SELECT skill_id,skill_name\s
                             FROM inserted_skill
                             UNION ALL
                             SELECT skill_id,skill_name FROM skills
                             WHERE LOWER(skill_name)=LOWER(:name)
                             LIMIT 1
                       ),
                linked AS(
                             INSERT INTO profile_skills(profile_id,skill_id)
                             SELECT :profileId,skill_id FROM target_skill
                             ON CONFLICT (profile_id,skill_id) DO NOTHING 
                             RETURNING skill_id
                         )
                SELECT ts.skill_id AS skillId,ts.skill_name As skillName
                FROM target_skill ts
                INNER JOIN linked l ON ts.skill_id=l.skill_id
        \s""",
            nativeQuery = true
    )
    Optional<SkillResponse> insertSkill(@Param("profileId")Long profileId,@Param("name")String skillName);
    @Modifying
    @Query(
             value= """
                     DELETE FROM profile_skills
                     WHERE profile_id= :profileId AND skill_id= :skillId
            """,
            nativeQuery = true
    )
    int removeSkillFromProfile(@Param("profileId")Long profileId,@Param("skillId")Long skillId);
}
