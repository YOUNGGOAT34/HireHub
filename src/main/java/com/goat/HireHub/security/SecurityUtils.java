package com.goat.HireHub.security;
import com.goat.HireHub.security.dto.AuthenticatedUser;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;


@Component
public class SecurityUtils {
    public AuthenticatedUser getCurrentUser() {

        Authentication auth=SecurityContextHolder.getContext().getAuthentication();

        if(auth!=null && auth.getPrincipal() instanceof CustomUserDetails userDetails){
             return userDetails.getUser();
        }
       throw new AuthenticationCredentialsNotFoundException("No authenticated user found in session");
    }

    public CustomUserDetails currentPrincipal(){
         Authentication auth=SecurityContextHolder.getContext().getAuthentication();
         if(auth==null || !(auth.getPrincipal() instanceof CustomUserDetails principal )){
             throw new AuthenticationCredentialsNotFoundException("No authenticated user found in the session");
         }
         return principal;
    }

    public Long currentUserId(){
         return currentPrincipal().getUser().id();
    }
    public String currentEmail(){
         return currentPrincipal().getUser().email();
    }



}