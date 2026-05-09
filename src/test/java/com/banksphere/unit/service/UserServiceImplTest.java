package com.banksphere.unit.service;

import com.banksphere.dto.response.UserDto;
import com.banksphere.entity.User;
import com.banksphere.mapper.UserMapper;
import com.banksphere.repository.UserRepository;
import com.banksphere.service.impl.UserServiceImpl;
import com.banksphere.util.MessageUtils;
import com.banksphere.util.SecurityUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private SecurityUtils securityUtils;
    @Mock private UserMapper userMapper;
    @Mock private MessageUtils messageUtils;
    @InjectMocks private UserServiceImpl userService;

    private User user;
    private UserDto userDto;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("jean@banksphere.com");

        userDto = new UserDto(1L, "CUST-001", "Jean", "Dupont", "jean@banksphere.com", null, null, null, null, null, null, null, null);
    }

    @Test
    void getCurrentUserProfile_Success() {
        when(securityUtils.getCurrentUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.toDto(user)).thenReturn(userDto);

        UserDto result = userService.getCurrentUserProfile();

        assertNotNull(result);
        assertEquals("jean@banksphere.com", result.email());
    }
}