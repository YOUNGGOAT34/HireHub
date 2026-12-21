package com.goat.HireHub.user;

import com.goat.HireHub.profile.CandidateProfile;
import com.goat.HireHub.user.dto.UserResponse;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {
     public static Specification<User> firstNameMatches(String firstName){
          return (root,query,criteriaBuilder)->{
               if(firstName==null || firstName.isBlank()) return null;

               return criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")),"%"+firstName.toLowerCase()+"%");
          };
     }

    public static Specification<User> lastNameMatches(String lastName){
        return (root,query,criteriaBuilder)->{
            if(lastName==null || lastName.isBlank()) return null;

            return criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")),"%"+lastName.toLowerCase()+"%");
        };
    }

    public static Specification<User> usernameMatches(String username){
        return (root,query,criteriaBuilder)->{
            if(username==null || username.isBlank()) return null;

            return criteriaBuilder.like(criteriaBuilder.lower(root.get("username")),"%"+username.toLowerCase()+"%");
        };

    }

    public static Specification<User>withFilters(String firstName,String lastName,String username){
         return UserSpecification.firstNameMatches(firstName)
                .and(UserSpecification.lastNameMatches(lastName))
                .and(UserSpecification.usernameMatches(username));
    }

    public static Predicate searchStatusMatches(Root<CandidateProfile> profile,
                                            CriteriaBuilder cb,
                                            SearchStatus searchStatus
                                              ){
               if(searchStatus==null) return null;
               return cb.equal(profile.get("searchStatus"),searchStatus);
    }

}
