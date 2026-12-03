package com.campusmarketplace.marketplace.service;

import com.campusmarketplace.marketplace.dto.UserRegistrationRequest;
import com.campusmarketplace.marketplace.dto.UserResponse;
import com.campusmarketplace.marketplace.entity.User;
import com.campusmarketplace.marketplace.enums.Role;
import com.campusmarketplace.marketplace.exception.DuplicateResourceException;
import com.campusmarketplace.marketplace.exception.ResourceNotFoundException;
import com.campusmarketplace.marketplace.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, passwordEncoder);
    }

    private UserRegistrationRequest request(String email, String phone) {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setFirstName("Ahmed");
        request.setLastName("Ali");
        request.setEmail(email);
        request.setPhone(phone);
        request.setPassword("password123");
        return request;
    }

    private User existingUser(String email, String phone) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFirstName("Old");
        user.setLastName("Name");
        user.setEmail(email);
        user.setPhone(phone);
        return user;
    }

    @Test
    void addUser_hashesPasswordAndAssignsUserRole() {
        when(passwordEncoder.encode("password123")).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.addUser(request("ahmed@campus.edu", null));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertThat(saved.getValue().getPassword()).isEqualTo("hashed-password");
        assertThat(saved.getValue().getRole()).isEqualTo(Role.USER);
        assertThat(response.email()).isEqualTo("ahmed@campus.edu");
    }

    @Test
    void addUser_duplicateEmail_throwsAndDoesNotSave() {
        when(userRepository.existsByEmail("ahmed@campus.edu")).thenReturn(true);

        assertThatThrownBy(() -> userService.addUser(request("ahmed@campus.edu", null)))
                .isInstanceOf(DuplicateResourceException.class);

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void addUser_duplicatePhone_throwsAndDoesNotSave() {
        when(userRepository.existsByPhone("01000000000")).thenReturn(true);

        assertThatThrownBy(() -> userService.addUser(request("ahmed@campus.edu", "01000000000")))
                .isInstanceOf(DuplicateResourceException.class);

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getUserById_unknownId_throwsNotFound() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteUser_unknownId_throwsNotFoundAndDoesNotDelete() {
        UUID id = UUID.randomUUID();
        when(userRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> userService.deleteUser(id))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(userRepository, never()).deleteById(any(UUID.class));
    }

    @Test
    void updateUser_emailBelongsToAnotherAccount_throwsDuplicate() {
        User user = existingUser("old@campus.edu", null);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("taken@campus.edu")).thenReturn(true);

        assertThatThrownBy(() -> userService.updateUser(user.getId(), request("taken@campus.edu", null)))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void updateUser_keepingSameEmail_updatesFieldsWithoutEmailCheck() {
        User user = existingUser("ahmed@campus.edu", null);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        UserResponse response = userService.updateUser(user.getId(), request("ahmed@campus.edu", null));

        assertThat(response.firstName()).isEqualTo("Ahmed");
        assertThat(response.lastName()).isEqualTo("Ali");
        verify(userRepository, never()).existsByEmail(any(String.class));
    }
}
