package com.goat.HireHub.profile.dto;

import com.goat.HireHub.user.SearchStatus;

public record ProfileSummaryResponse(
        Long id,
        String firstName,
        String lastName,
        String username,
        String email,
        String headline,
        String summary,
        SearchStatus searchStatus
){}
