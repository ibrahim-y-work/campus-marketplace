package com.campusmarketplace.marketplace.service;

import com.campusmarketplace.marketplace.dto.UserRegistrationRequest;
import com.campusmarketplace.marketplace.dto.UserResponse;
import com.campusmarketplace.marketplace.entity.User;
import com.campusmarketplace.marketplace.enums.Role;
import com.campusmarketplace.marketplace.exception.DuplicateResourceException;
import com.campusmarketplace.marketplace.exception.ResourceNotFoundException;
import com.campusmarketplace.marketplace.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private User convertDTOToUser(UserRegistrationRequest user) {
        User realUser = new User();
        realUser.setFirstName(user.getFirstName());
        realUser.setLastName(user.getLastName());
        realUser.setEmail(user.getEmail());
        realUser.setPhone(user.getPhone());
        realUser.setPassword(passwordEncoder.encode(user.getPassword()));
        realUser.setRole(Role.USER);
        return realUser;
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with this ID does not exist"));
    }

    @Transactional
    public UserResponse addUser(UserRegistrationRequest request) {
        // email must be unique
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is used before");
        }

        // phone number must be unique
        if (request.getPhone() != null && userRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateResourceException("Phone Number is used before");
        }

        User savedUser = userRepository.save(convertDTOToUser(request));
        return UserResponse.fromEntity(savedUser);
    }

    @Transactional
    public void deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User with this ID does not exist");
        }

        userRepository.deleteById(id);
    }

    @Transactional
    public UserResponse updateUser(UUID id, UserRegistrationRequest request) {
        User existingUser = findUserOrThrow(id);

        if (!existingUser.getEmail().equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already in use by another account");
        }

        if (request.getPhone() != null && !request.getPhone().equals(existingUser.getPhone())
                && userRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateResourceException("Phone is already in use by another account");
        }

        existingUser.setFirstName(request.getFirstName());
        existingUser.setLastName(request.getLastName());
        existingUser.setEmail(request.getEmail());
        existingUser.setPhone(request.getPhone());

        return UserResponse.fromEntity(existingUser);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID id) {
        return UserResponse.fromEntity(findUserOrThrow(id));
    }
}
