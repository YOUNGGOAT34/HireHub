package com.goat.HireHub.feed.dto;

import com.goat.HireHub.job.EmploymentType;
import com.goat.HireHub.job.ExperienceLevel;
import com.goat.HireHub.job.WorkplaceType;

import java.math.BigDecimal;
import java.time.Instant;

public record UserFeedResponse(
                               Long id,
                               String title,
                               BigDecimal jobSalary,
                               Long companyId,
                               String companyName,
                               String location,
                               Instant createdAt,
                               ExperienceLevel experienceLevel,
                               WorkplaceType workPlaceType,
                               EmploymentType employmentType,
                               String url,
                               String matching,
                               String missing,
                               Double scorePercentage
                               ) {
     public static UserFeedResponse from(UserFeed feed,SkillBreakDown breakdown){
         return new UserFeedResponse(feed.getId(),
                 feed.getTitle(),
                 feed.getJobSalary(),
                 feed.getCompanyId(),
                 feed.getCompanyName(),
                 feed.getLocation(),
                 feed.getCreatedAt(),
                 feed.getExperienceLevel(),
                 feed.getWorkplaceType(),
                 feed.getEmploymentType(),
                 feed.getUrl(),
                 breakdown.getMatching(),
                 breakdown.getMissing(),
                 calculatePercentage(feed.getScore())
                 );
     }

     public static Double calculatePercentage(Double score){
          return score==null?0.0:Math.round(score*1000.0)/10.0;
     }
}
