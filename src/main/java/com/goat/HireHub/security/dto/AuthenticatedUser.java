package com.goat.HireHub.security.dto;

public record AuthenticatedUser(
        Long id,
        String email,
        String passwordHash
) {
    @Override
    public String toString(){
        return "AuthenticatedUser[id=" +id + ", email="+email+ "]";
    }
}
