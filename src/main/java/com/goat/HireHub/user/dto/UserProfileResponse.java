package com.goat.HireHub.user.dto;

import com.goat.HireHub.user.User;

public record UserProfileResponse(String firstName, String lastName, String email, String username) {
     public static UserProfileResponse from(User user){
          return new UserProfileResponse(user.getFirstName(),user.getLastName(),user.getEmail(),user.getUsername());
     }
}
