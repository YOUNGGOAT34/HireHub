package com.goat.HireHub.job;

import java.time.Duration;
import java.time.Instant;

public enum DatePosted {
       ANY_TIME(null),PAST_24_HOURS(Duration.ofHours(24)),PAST_WEEK(Duration.ofDays(7)),
      PAST_MONTH(Duration.ofDays(30));
      private final Duration duration;
     DatePosted(Duration duration){
         this.duration=duration;
     }
     public Instant getInstantCutOff(){
          return duration==null?null : Instant.now().minus(duration);
     }
}
