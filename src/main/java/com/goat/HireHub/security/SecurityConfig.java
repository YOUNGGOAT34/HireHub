package com.goat.HireHub.security;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter authenticationFilter) {
        this.jwtAuthenticationFilter = authenticationFilter;
    }
//
//    @Bean // Registers BCryptPasswordEncoder in Spring's application context
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(
//            HttpSecurity http,
//            AuthenticationProvider authenticationProvider,
//            RestAuthenticationEntryPoint entryPoint,
//            RestAccessDeniedHandler accessDeniedHandler)
//            throws Exception {
//
//        http
//
//                .authenticationProvider(authenticationProvider)
//                .exceptionHandling(ex->
//                        ex.authenticationEntryPoint(entryPoint)
//                                .accessDeniedHandler(accessDeniedHandler)
//                )
//
//
//        return http.build();
//    }
//
//    @Bean
//    public AuthenticationProvider authenticationProvider(CustomUserDetailsService userDetailsService,PasswordEncoder passwordEncoder){
//        DaoAuthenticationProvider provider=new DaoAuthenticationProvider(userDetailsService);
//        provider.setPasswordEncoder(passwordEncoder);
//        return provider;
//    }
//
//    @Bean
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception{
//         return configuration.getAuthenticationManager();
//    }


//    private final JwtAuthenticationFilter jwtAuthenticationFilter;
//    public SecurityConfig(JwtAuthenticationFilter authenticationFilter){
//        this.jwtAuthenticationFilter=authenticationFilter;
//    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   RestAuthenticationEntryPoint entryPoint,
                                                   RestAccessDeniedHandler accessDenied,
                                                   AuthenticationProvider authenticationProvider
                                                   ){
         http
                 .csrf(csrf->csrf.disable())
                 .cors(Customizer.withDefaults())
                 .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                 .exceptionHandling(ex->
                         ex.authenticationEntryPoint(entryPoint)
                                 .accessDeniedHandler(accessDenied)
                         )
                 .authenticationProvider(authenticationProvider)
                 .authorizeHttpRequests(
                           auth-> auth
                                   .requestMatchers("/error").permitAll()
                                   .requestMatchers("/auth/**").permitAll()
                                   .requestMatchers(HttpMethod.GET,"/jobs/**","/companies/**").permitAll()
                                   .requestMatchers("/swagger-ui.html","/swagger-ui/**","/v3/api-docs/**").permitAll()
                                   .anyRequest().authenticated())
                 .addFilterBefore(jwtAuthenticationFilter,UsernamePasswordAuthenticationFilter.class);
                 return http.build();
    }
   @Bean
    PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
    @Bean
    public AuthenticationProvider authenticationProvider(CustomUserDetailsService userDetailsService,
                                                         PasswordEncoder passwordEncoder
                                                         ){
         DaoAuthenticationProvider provider=new DaoAuthenticationProvider(userDetailsService);
         provider.setPasswordEncoder(passwordEncoder);
         return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration){
        return configuration.getAuthenticationManager();
    }

    @Bean
    FilterRegistrationBean<JwtAuthenticationFilter> disableJwtServletRegistration(JwtAuthenticationFilter filter){
        FilterRegistrationBean<JwtAuthenticationFilter> registration=new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(){
          CorsConfiguration config=new CorsConfiguration();
          config.setAllowedOrigins(List.of("http://localhost:5500","http://127.0.0.1:5500"));
          config.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
          config.setAllowedHeaders(List.of("Authorization","Content-Type"));
          config.setMaxAge(3600L);
          UrlBasedCorsConfigurationSource source=new UrlBasedCorsConfigurationSource();
          source.registerCorsConfiguration("/**",config);
          return source;
    }
}