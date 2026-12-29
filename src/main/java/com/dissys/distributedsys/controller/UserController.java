package com.dissys.distributedsys.controller;

import com.dissys.distributedsys.dto.UserRegistrationRequest;
import com.dissys.distributedsys.entity.FileMetadata;
import com.dissys.distributedsys.entity.User;
import com.dissys.distributedsys.service.FileMetadataService;
import com.dissys.distributedsys.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final FileMetadataService fileMetadataService;

    public UserController(UserService userService,
                          FileMetadataService fileMetadataService) {
        this.userService = userService;
        this.fileMetadataService = fileMetadataService;
    }

    @GetMapping
    public List<User> findAllUsers() {
        return userService.findAllUsers();
    }
    @PostMapping
    public User createUser(@Valid @RequestBody UserRegistrationRequest request) {
        return userService.createUser(request);
    }
    @GetMapping("/{userId}/files")
    public List<FileMetadata> findUserFiles(@PathVariable Long userId) {
        userService.findById(userId);
        return fileMetadataService.findByOwnerId(userId);
    }

}

