package com.goat.HireHub.company.dto;

import com.goat.HireHub.company.Industry;

public record CompanyResponseSummary(Long id,
                                     String name,
                                     String tagline,
                                     Industry industry,
                                     String location,
                                     int openJobs){}
