package com.banksphere.mapper;

import com.banksphere.dto.request.RegisterRequest;
import com.banksphere.dto.request.UpdateProfileRequest;
import com.banksphere.dto.response.UserDto;
import com.banksphere.entity.User;
import com.banksphere.enums.Gender;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    /**
     * Convertit une entité User en DTO Response (pour l'API)
     */
    public UserDto toDto(User user) {
        if (user == null) {
            return null;
        }

        return new UserDto(
                user.getId(),
                user.getCustomerNumber(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getStatus() != null ? user.getStatus().name() : null,
                user.getRoles() != null ?
                        user.getRoles().stream()
                                .map(role -> role.getName())
                                .toList() : null,
                user.getCreatedAt(),
                user.getLastLoginAt(),
                // Nouveaux champs ajoutés
                user.getBirthDate(),
                user.getGender() != null ? user.getGender().name() : null,
                user.getNationality()
        );
    }

    /**
     * Convertit un RegisterRequest en entité User (utilisé lors de l'inscription)
     */
    public User toEntityFromRegister(RegisterRequest request) {
        if (request == null) {
            return null;
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        // passwordHash sera géré dans le service
        return user;
    }

    /**
     * Mise à jour partielle d'un User existant à partir d'un UpdateProfileRequest
     * Tous les champs sont optionnels
     */
    public void updateEntityFromRequest(User user, UpdateProfileRequest request) {
        if (request == null) return;

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBirthDate() != null) {
            user.setBirthDate(request.getBirthDate());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getNationality() != null) {
            user.setNationality(request.getNationality());
        }
        if (request.getAddress() != null) {
            user.setAddress(request.getAddress());
        }

    }
}