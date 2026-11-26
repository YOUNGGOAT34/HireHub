
package com.goat.HireHub.security;


import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.http.HttpHeaders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log=LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService,UserDetailsService userDetailsService){
         this.jwtService=jwtService;
         this.userDetailsService=userDetailsService;

    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String header=request.getHeader(HttpHeaders.AUTHORIZATION);
        if(header==null || !header.startsWith("Bearer ")){
            log.debug("No bearer token,continuing as anonymous");
            filterChain.doFilter(request,response);
            return;
        }

        String token=header.substring(7).trim();
        log.debug("Bearer token received, length {}",token.length());
        try{
             String email=jwtService.extractEmail(token);
             if(email!=null && SecurityContextHolder.getContext().getAuthentication()==null){
                 UserDetails user=userDetailsService.loadUserByUsername(email);

                 boolean accountUsable=user.isEnabled()
                         && user.isAccountNonLocked()
                         && user.isAccountNonExpired()
                         && user.isCredentialsNonExpired();

                 if(accountUsable && jwtService.isTokenValid(token,user)){
                     log.debug("Token accepted for {}",user.getUsername());
                 }else{
                     log.debug("Token rejected: account unusable or token not for this user");
                 }
             }
        }catch(JwtException | IllegalArgumentException e){
             log.debug("JWT rejected: {}",e.getClass().getSimpleName());
        }
        filterChain.doFilter(request,response);
    }


//    @Override
//    protected void doFilterInternal(
//            HttpServletRequest request,
//            HttpServletResponse response,
//            FilterChain filterChain)
//            throws ServletException, IOException {
//
//        final String authHeader = request.getHeader("Authorization");
//
//        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        final String token = authHeader.substring(7);
//        final String email;
//
//        try {
//            email = jwtService.extractEmail(token);
//        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        if (email != null
//                && SecurityContextHolder.getContext().getAuthentication() == null) {
//
//            UserDetails userDetails =
//                    userDetailsService.loadUserByUsername(email);
//
//            if (jwtService.isTokenValid(token, userDetails)) {
//
//                UsernamePasswordAuthenticationToken authentication =
//                        new UsernamePasswordAuthenticationToken(
//                                userDetails,
//                                null,
//                                userDetails.getAuthorities()
//                        );
//
//                authentication.setDetails(
//                        new WebAuthenticationDetailsSource()
//                                .buildDetails(request)
//                );
//
//                SecurityContextHolder.getContext()
//                        .setAuthentication(authentication);
//            }
//        }
//
//        filterChain.doFilter(request, response);
//    }
}
