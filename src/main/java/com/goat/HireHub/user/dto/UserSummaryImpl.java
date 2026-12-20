package com.goat.HireHub.user.dto;

import com.goat.HireHub.user.SearchStatus;

public record UserSummaryImpl(
          Long id,
          String firstName,
          String lastName,
          String headline,
          SearchStatus searchStatus
) implements UserSummary {
    @Override
    public Long getId() {
        return id;
    }

    @Override
    public String getFirstName() {
        return firstName;
    }

    @Override
    public String getLastName() {
        return lastName;
    }

    @Override
    public String getHeadline() {
        return headline;
    }

    @Override
    public SearchStatus getSearchStatus() {
        return searchStatus;
    }
}
