package com.goat.HireHub.user.dto;

import com.goat.HireHub.user.SearchStatus;

public interface UserSummary {
    Long getId();
    String getFirstName();
    String getLastName();
    String getHeadline();
    SearchStatus getSearchStatus();
}
