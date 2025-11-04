package com.example.service;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.quizapp.entity.User;
import com.example.quizapp.repository.UserRepository;
import com.example.quizapp.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("john");
        user.setPassword("12345");
        user.setRole("USER");
    }

    // ----------------------- saveUser() -----------------------
    @Test
    void testSaveUser_ShouldEncodePasswordAndSetDefaultRole() {
        user.setRole(null); // should default to USER
        when(passwordEncoder.encode("12345")).thenReturn("encodedPassword");

        userService.saveUser(user);

        assertEquals("USER", user.getRole());
        assertEquals("encodedPassword", user.getPassword());
        verify(userRepository, times(1)).save(user);
    }

  

    @Test
    void testValidateUser_ShouldReturnFalse_WhenUserNotFound() {
        when(userRepository.findByUsername("unknown")).thenReturn(null);

        boolean result = userService.validateUser("unknown", "pass");
        assertFalse(result);
    }

    @Test
    void testValidateUser_ShouldReturnFalse_WhenPasswordDoesNotMatch() {
        when(userRepository.findByUsername("john")).thenReturn(user);

        boolean result = userService.validateUser("john", "wrongPassword");
        assertFalse(result);
    }

    // ----------------------- getAllUsers() -----------------------
    @Test
    void testGetAllUsers_ShouldReturnListOfUsers() {
        List<User> users = Arrays.asList(user, new User());
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
        verify(userRepository, times(1)).findAll();
    }

    // ----------------------- getUserById() -----------------------
    @Test
    void testGetUserById_ShouldReturnUser_WhenExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        User result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals("john", result.getUsername());
    }

    @Test
    void testGetUserById_ShouldReturnNull_WhenNotExists() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        User result = userService.getUserById(99L);

        assertNull(result);
    }

    // ----------------------- deleteUser() -----------------------
    @Test
    void testDeleteUser_ShouldCallRepositoryDelete() {
        doNothing().when(userRepository).deleteById(1L);

        userService.deleteUser(1L);

        verify(userRepository, times(1)).deleteById(1L);
    }

    // ----------------------- findByUsername() -----------------------
    @Test
    void testFindByUsername_ShouldReturnUser() {
        when(userRepository.findByUsername("john")).thenReturn(user);

        User result = userService.findByUsername("john");

        assertNotNull(result);
        assertEquals("john", result.getUsername());
        verify(userRepository, times(1)).findByUsername("john");
    }
}

