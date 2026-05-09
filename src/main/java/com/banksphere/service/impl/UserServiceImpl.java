package com.banksphere.service.impl;

import com.banksphere.aspect.annotation.Audit;
import com.banksphere.constant.MessageConstant;
import com.banksphere.dto.request.UpdateProfileRequest;
import com.banksphere.dto.request.UserSearchDto;
import com.banksphere.dto.response.AuthResponse;
import com.banksphere.dto.response.UserDto;
import com.banksphere.entity.BankAccount;
import com.banksphere.exception.BusinessException;
import com.banksphere.filter.specification.AccountSpecification;
import com.banksphere.filter.specification.SoftDeleteSpecification;
import com.banksphere.filter.specification.UserSpecification;
import com.banksphere.mapper.UserMapper;
import com.banksphere.entity.User;
import com.banksphere.enums.UserStatus;
import com.banksphere.repository.UserRepository;
import com.banksphere.service.UserService;
import com.banksphere.util.MessageUtils;
import com.banksphere.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final SecurityUtils securityUtils;
    private final MessageUtils messageUtils;

    @Audit(action = "UPDATE_PROFILE", module = "USER")
    @Override
    public AuthResponse updateProfile(UpdateProfileRequest request) {
        String email = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable"));

        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPhoneNumber() != null) user.setPhoneNumber(request.getPhoneNumber());

        user = userRepository.save(user);
        return new AuthResponse("Profil mis à jour avec succès", user.getCustomerNumber(), "CLIENT");
    }

    @Audit(action = "GET_CURRENT_USER_PROFILE", module = "USER")
    @Override
    public UserDto getCurrentUserProfile() {
        Long currentUserId = securityUtils.getCurrentUserId();

        if (currentUserId == null) {
            throw new BusinessException(messageUtils.getMessage(MessageConstant.ERROR_UNAUTHORIZED));
        }

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException(messageUtils.getMessage(MessageConstant.ERROR_USER_NOT_FOUND)));

        return userMapper.toDto(user);
    }

    @Audit(action = "GET_ALL_USERS", module = "ADMIN")
    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public Page<UserDto> getAllUsers(UserSearchDto searchDto, Pageable pageable) {
        Specification<User> spec = SoftDeleteSpecification.notDeleted();

        if (searchDto != null) {
            spec = spec.and(UserSpecification.withSearch(searchDto));
        }
        return userRepository.findAll(spec,pageable)
                .map(userMapper::toDto);
    }

    @Audit(action = "GET_USER_BY_ID", module = "ADMIN")
    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable"));
        return userMapper.toDto(user);
    }

    @Audit(action = "BLOCK_USER", module = "ADMIN")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public void blockUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable"));
        user.setStatus(UserStatus.LOCKED);
        userRepository.save(user);
    }

    @Audit(action = "UNBLOCK_USER", module = "ADMIN")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public void unblockUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable"));
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }
}