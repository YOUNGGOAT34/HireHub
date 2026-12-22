package com.goat.HireHub.job;

import com.goat.HireHub.skill.Skill;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Set;

public class JobSpecification {

    public static Specification<Job> containsKeyword(String titleOrKeyword){
          return (root,query,criteriaBuilder)->{
                if(titleOrKeyword==null || titleOrKeyword.isBlank()) return null;

                //titleOrKeyword contains
                String normalizedKeyword=titleOrKeyword.trim().toLowerCase();
                /*
                   force the regex engine to treat every character in the search term as
                   literal text rather than a regex command like for c++ and node.js
                   the + and the . as literal text
                 */
              String regexPattern = getRegexPattern(normalizedKeyword);
              Predicate titleContains=criteriaBuilder.isTrue(
                           criteriaBuilder.function(
                                    "regexp_like",
                                    Boolean.class,
                                   criteriaBuilder.lower(root.get("title")),
                                   criteriaBuilder.literal(regexPattern)
                           )
                );
                //any of the skills matches
                Subquery<Long> subquery=query.subquery(Long.class);
                Root<Job> subJob=subquery.correlate(root);
                Join<Job, Skill> skill=subJob.join("jobSkills");

                subquery.select(criteriaBuilder.literal(1L))
                        .where(
                             criteriaBuilder.equal(criteriaBuilder.lower(skill.get("name")),
                                     normalizedKeyword)
                        );
                Predicate hasSkill=criteriaBuilder.exists(subquery);
                return criteriaBuilder.or(titleContains,hasSkill);
          };
     }

    private static @NonNull String getRegexPattern(String normalizedKeyword) {
        String escaped = normalizedKeyword.replaceAll("([.+*?^${}()|\\[\\]\\\\])", "\\\\$1");
        /*
        *  create the boundary,
        *  ^ the match must be at the start of a string ,| or immediately preceded by a non-word character
        * like space,comma or punctuation-- anything that isn't a lowercase,number or underscore
        * $ the match must be at the end of a string or immediately followed by a non-word character
        */
        String regexPattern="(^|[^a-z0-9_])"+escaped+"($|[^a-z0-9_])";
        return regexPattern;
    }

    public static Specification<Job> salaryAtLeast(BigDecimal minSalary){
           return (root,query,criteriaBuilder)->{
                 if (minSalary==null) return null;
                 return criteriaBuilder.greaterThanOrEqualTo(root.get("salary"),minSalary);
           };
     }


    public static Specification<Job> salaryAtMost(BigDecimal maxSalary){
        return (root,query,criteriaBuilder)->{
            if (maxSalary==null) return null;

            return criteriaBuilder.lessThanOrEqualTo(root.get("salary"),maxSalary);
        };
    }
     public static Specification<Job> byCompany(String companyName){
          return (root,query,criteriaBuilder)->{
               if(companyName==null || companyName.isBlank()) return null;
               return criteriaBuilder.like(criteriaBuilder.lower(root.get("company").get("name")),"%"+companyName.trim().toLowerCase()+"%");
          };
     }
    public static Specification<Job> byCompanyId(Long companyId) {
         return (root, query, criteriaBuilder) ->{
               if(companyId==null) return null;
               return criteriaBuilder.equal(root.get("company").get("id"),companyId);
         };

    }
    public static Specification<Job> byLocation(String location) {
        return (root,query,criteriaBuilder)->{
            if(location==null || location.isBlank()) return null;
            return criteriaBuilder.equal(criteriaBuilder.lower(root.get("location")),location.trim().toLowerCase());
        };
    }

    public static Specification<Job> byWorkPlaceType(Set<WorkplaceType> workplaceTypes) {
        return (root,query,criteriaBuilder)->{
            if(workplaceTypes==null || workplaceTypes.isEmpty()) return null;
            return (root.get("workPlaceType").in(workplaceTypes));
        };
    }

    public static Specification<Job> byExperienceLevel(Set<ExperienceLevel> experienceLevel) {
        return (root,query,criteriaBuilder)->{
            if(experienceLevel==null) return null;
            return root.get("experienceLevel").in(experienceLevel);
        };
    }
    public static Specification<Job> byEmploymentType(Set<EmploymentType> employmentType) {
        return (root,query,criteriaBuilder)->{
            if(employmentType==null) return null;
            return root.get("employmentType").in(employmentType);
        };
    }
    private static Specification<Job> byDatePosted(DatePosted datePosted) {
        return(root,query,criteriaBuilder)->{
             if(datePosted==null || datePosted.equals(DatePosted.ANY_TIME)) return null;
             return criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"),datePosted.getInstantCutOff());
        };
    }
    public static Specification<Job> withFilters(
            String title,
            BigDecimal minSalary,
            BigDecimal maxSalary,
            String location,
            DatePosted datePosted,
            String companyName,
            Long companyId,
            Set<WorkplaceType> workPlaceTypes,
            Set<ExperienceLevel> experienceLevel,
            Set<EmploymentType> employmentType
    ){
        return JobSpecification
                .containsKeyword(title)
                .and(JobSpecification.salaryAtLeast(minSalary))
                .and(JobSpecification.byCompany(companyName))
                .and(JobSpecification.salaryAtMost(maxSalary))
                .and(JobSpecification.byLocation(location))
                .and(JobSpecification.byDatePosted(datePosted))
                .and(JobSpecification.byCompanyId(companyId))
                .and(JobSpecification.byWorkPlaceType(workPlaceTypes))
                .and(JobSpecification.byExperienceLevel(experienceLevel))
                .and(JobSpecification.byEmploymentType(employmentType));
    }


}
