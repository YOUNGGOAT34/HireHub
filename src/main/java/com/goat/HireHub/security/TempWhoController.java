package com.goat.HireHub.security;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TempWhoController {
    private final SecurityUtils securityUtils;

    public TempWhoController(SecurityUtils securityUtils){
         this.securityUtils=securityUtils;
    }

    @GetMapping("/jobs/tmp-who")
    public Long who(){
         return securityUtils.getCurrentUser();
    }
}
