package com.campusmarketplace.marketplace.restcontroller;

import com.campusmarketplace.marketplace.dto.UserRegistrationRequest;
import com.campusmarketplace.marketplace.dto.UserResponse;
import com.campusmarketplace.marketplace.entity.User;
import com.campusmarketplace.marketplace.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static com.campusmarketplace.marketplace.dto.UserResponse.fromEntity;

@RestController
@RequestMapping("api/v1/users")
public class UserRestController {
    private final UserService userService;

    @Autowired
    public UserRestController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> addUser(@Valid @RequestBody UserRegistrationRequest request){
        User theUser=userService.addUser(request);
        UserResponse theUserResponse=fromEntity(theUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(theUserResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable UUID id, @Valid @RequestBody UserRegistrationRequest request){
        User theUser=userService.updateUser(id,request);
        UserResponse theUserResponse=fromEntity(theUser);
        return ResponseEntity.status(HttpStatus.OK).body(theUserResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id){
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable UUID id){
        User theUser=userService.getUserById(id);
        UserResponse theUserResponse=fromEntity(theUser);
        return ResponseEntity.status(HttpStatus.OK).body(theUserResponse);
    }
}
