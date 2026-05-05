package com.example.sampleprojectforprreviewassistant.service;

import com.example.sampleprojectforprreviewassistant.dto.UserPatchRequest;
import com.example.sampleprojectforprreviewassistant.dto.UserRequest;
import com.example.sampleprojectforprreviewassistant.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserResponse createUser(UserRequest request);

    UserResponse getUserById(Long id);

    Page<UserResponse> getAllUsers(Pageable pageable);

    UserResponse updateUser(Long id, UserRequest request);

    UserResponse patchUser(Long id, UserPatchRequest request);

    void deleteUser(Long id);
}
