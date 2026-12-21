package com.goat.HireHub.user;


import com.goat.HireHub.user.dto.UserSummary;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.domain.Specification;

public interface UserRepositoryCustom {
    Slice<UserSummary> searchUsers(Specification<User> spec,
                                   SearchStatus searchStatus,String skillName,
                                   String headline,
                                   Pageable pageable);
}
