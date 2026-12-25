package com.goat.HireHub.company;

import org.springframework.data.jpa.domain.Specification;

public class CompanySpecification{
       private static Specification<Company> nameContains(String name){
            return(root,query,criteriaBuilder)->{
                 if(name==null || name.isBlank()) return null;

                 String escapedName=name.trim().toLowerCase()
                         .replace("\\","\\\\")
                         .replace("%","\\%")
                         .replace("_","\\_");

                 return criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),"%"+escapedName+"%",'\\');
            };
       }

       private static Specification<Company> hasIndustry(Industry industry){
                return (root,query,cb)->{
                      if(industry==null) return null;
                      return cb.equal(root.get("industry"),industry);
                };
       }

       private static Specification<Company> locationContains(String location){
            return (root,q,cb)->{
                    if(location==null || location.isBlank()) return null;
                    String escapedLocation=location.trim().toLowerCase()
                            .replace("\\","\\\\")
                            .replace("%","\\%")
                            .replace("_","\\_");
                    return cb.like(cb.lower(root.get("location")),"%"+escapedLocation+"%",'\\');
            };
       }

       public static Specification<Company> withFilters(String name,String location,Industry industry){
               return CompanySpecification.nameContains(name)
                       .and(hasIndustry(industry))
                       .and(locationContains(location));
       }

}
