package com.goat.HireHub.user;

import com.goat.HireHub.profile.CandidateProfile;
import com.goat.HireHub.skill.Skill;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {
     public static Specification<User> firstNameMatches(String firstName){
          return (root,query,criteriaBuilder)->{
               if(firstName==null || firstName.isBlank()) return null;
               String escapedFirstName=firstName.trim().toLowerCase()
                       .replace("\\","\\\\")
                       .replace("%","\\%")
                       .replace("_","\\_");
               return criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")),"%"+escapedFirstName+"%",'\\');
          };
     }

    public static Specification<User> lastNameMatches(String lastName){
        return (root,query,criteriaBuilder)->{
            if(lastName==null || lastName.isBlank()) return null;
            String escapedLastName=lastName.trim().toLowerCase()
                    .replace("\\","\\\\")
                    .replace("%","\\%")
                    .replace("_","\\_");
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")),"%"+escapedLastName+"%",'\\');
        };
    }


    public static Specification<User>withFilters(String firstName,String lastName,String username){
         return UserSpecification.firstNameMatches(firstName)
                .and(UserSpecification.lastNameMatches(lastName));
    }

    public static Predicate searchStatusMatches(Root<CandidateProfile> profile,
                                            CriteriaBuilder cb,
                                            SearchStatus searchStatus
                                              ){
               if(searchStatus==null) return null;
               return cb.equal(profile.get("searchStatus"),searchStatus);
    }

    public static Predicate hasSkill(
             Root<CandidateProfile> profile,
             CriteriaBuilder cb,
             CriteriaQuery<?> cq,
             String skillName
    ){

         if(skillName==null || skillName.isBlank()) return null;

         String escapedSkillName=skillName.replace("\\","\\\\")
                 .replace("%","\\%")
                 .replace("_","\\_");

        Subquery<Long> subquery=cq.subquery(Long.class);
         Root<CandidateProfile> subProfile=subquery.correlate(profile);
        Join<CandidateProfile, Skill> skill=subProfile.join("skills");

        subquery.select(cb.literal(1L))
                .where(
                         cb.like(cb.lower(skill.get("name")),"%"+escapedSkillName+"%",'\\')
                );

        return cb.exists(subquery);
    }

    public static Predicate headlineMatches(Root<CandidateProfile> profile,
                                            CriteriaBuilder cb,
                                            String headline
                                            ){
             if(headline==null || headline.isBlank()) return  null;
             String escapedHeadline=headline.trim().toLowerCase()
                     .replace("\\","\\\\")
                     .replace("%","\\%")
                     .replace("_","\\_");
             return cb.like(cb.lower(profile.get("headline")),"%"+escapedHeadline+"%",'\\');
    }
}
