package com.goatedairlines.v2.service.impl;

import com.goatedairlines.v2.dto.response.UserProfileResponse;
import com.goatedairlines.v2.entity.User;
import com.goatedairlines.v2.exception.ResourceNotFoundException;
import com.goatedairlines.v2.mapper.UserMapper;
import com.goatedairlines.v2.repository.UserRepository;
import com.goatedairlines.v2.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return userMapper.toProfileResponse(user);
    }

}
