package com.banksphere.service;

import com.banksphere.dto.request.UpdateProfileRequest;
import com.banksphere.dto.request.UserSearchDto;
import com.banksphere.dto.response.AuthResponse;
import com.banksphere.dto.response.UserDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    AuthResponse updateProfile(UpdateProfileRequest request);
    /**
     * Récupère le profil complet de l'utilisateur actuellement connecté
     */
    UserDto getCurrentUserProfile();
    Page<UserDto> getAllUsers(UserSearchDto searchDto, Pageable pageable);
    UserDto getUserById(Long id);
    void blockUser(Long id);
    void unblockUser(Long id);
}