package com.goatedairlines.v2.service;

import com.goatedairlines.v2.dto.response.UserProfileResponse;

public interface UserService {

    UserProfileResponse getProfile(Long userId);

}
