package com.goat.HireHub.devTests;

import com.goat.HireHub.security.CustomUserDetails;
import com.goat.HireHub.security.SecurityUtils;
import com.goat.HireHub.security.dto.AuthenticatedUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SecurityUtilsTest {
    private final SecurityUtils utils=new SecurityUtils();

    @AfterEach
    void clean(){
        SecurityContextHolder.clearContext();
    }

    private void loginAs(CustomUserDetails details){
         SecurityContext ctx=SecurityContextHolder.createEmptyContext();
         ctx.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                  details,null,details.getAuthorities()
         ));

         SecurityContextHolder.setContext(ctx);
    }

    @Test
    void returnsThePrincipalWhenLoggedIn(){
        CustomUserDetails details=new CustomUserDetails(new AuthenticatedUser(1L,"a@b.com","hash"));
        loginAs(details);
        assertSame(details,utils.currentPrincipal());
    }
    @Test
    void throwsWhenNoAuthentication(){
         assertThrows(AuthenticationCredentialsNotFoundException.class,utils::currentPrincipal);
    }
    @Test
    void throwsForAnonymous(){
        SecurityContext ctx=SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(new AnonymousAuthenticationToken(
                "key","anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"))
        ));
        SecurityContextHolder.setContext(ctx);

        assertThrows(AuthenticationCredentialsNotFoundException.class,utils::currentPrincipal);
    }
}
