package com.example.userservice.command.controller;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.userservice.command.command.UsersCreateCommand;
import com.example.userservice.command.command.UsersDeleteCommand;
import com.example.userservice.command.command.UsersUpdateCommand;
import com.example.userservice.command.data.UsersRepo;
import com.example.userservice.command.model.UsersRequest;


@RestController
@RequestMapping("/api/v1/users")
public class UserCommandController {
    private static final Logger logger = Logger.getLogger(UserCommandController.class.getName());
    @Autowired
    private CommandGateway commandGateway;
    @Autowired
    private UsersRepo usersRepos;
    @GetMapping("/getAll")
    public String getMethodName() {
        return "Hello, " + "!";
    }

    @PostMapping("/add")
    public CompletableFuture<Object> add(@RequestBody UsersRequest entity) {
        if (usersRepos.findByUsername(entity.getUsername()).isPresent()) {
            return CompletableFuture.completedFuture("Error: Username already exists");
        }
        if (usersRepos.findByEmail(entity.getEmail()).isPresent()) {
            return CompletableFuture.completedFuture("Error: Email already exists");
        }

        UsersCreateCommand command = UsersCreateCommand.builder()
                .id(UUID.randomUUID().toString())
                .username(entity.getUsername())
                .email(entity.getEmail())
                .password_hash(entity.getPassword_hash())
                .role(entity.getRole())
                .active(entity.isActive())
                .full_name(entity.getFull_name())
                .bio(entity.getBio())
                .avatar_url(entity.getAvatar_url())
                .cover_photo_url(entity.getCover_photo_url())
                .email_verified(entity.isEmail_verified())
                .last_login_at(entity.getLast_login_at())
                .created_at(entity.getCreated_at())
                .updated_at(entity.getUpdated_at())
                .build();
        logger.info("Sending UsersCreateCommand: " + command.getId());
        return commandGateway.send(command);
    }
    @PutMapping("/update/{id}")
    public CompletableFuture<Object> updateUser(@PathVariable String id, @RequestBody UsersRequest entity) {
        // Kiểm tra user có tồn tại không
        if (!usersRepos.existsById(id)) {
            return CompletableFuture.completedFuture("Error: User not found with ID: " + id);
        }
        
        // Kiểm tra username đã tồn tại cho user khác chưa
        if (entity.getUsername() != null && !entity.getUsername().isBlank()) {
            usersRepos.findByUsername(entity.getUsername()).ifPresent(existingUser -> {
                if (!existingUser.getId().equals(id)) {
                    throw new IllegalArgumentException("Username already exists for another user");
                }
            });
        }
        
        // Kiểm tra email đã tồn tại cho user khác chưa
        if (entity.getEmail() != null && !entity.getEmail().isBlank()) {
            usersRepos.findByEmail(entity.getEmail()).ifPresent(existingUser -> {
                if (!existingUser.getId().equals(id)) {
                    throw new IllegalArgumentException("Email already exists for another user");
                }
            });
        }
        
        UsersUpdateCommand command = UsersUpdateCommand.builder()
                .id(id)
                .username(entity.getUsername())
                .email(entity.getEmail())
                .password_hash(entity.getPassword_hash())
                .role(entity.getRole())
                .active(entity.isActive())
                .full_name(entity.getFull_name())
                .bio(entity.getBio())
                .avatar_url(entity.getAvatar_url())
                .cover_photo_url(entity.getCover_photo_url())
                .email_verified(entity.isEmail_verified())
                .last_login_at(entity.getLast_login_at())
                .created_at(entity.getCreated_at())
                .updated_at(entity.getUpdated_at())
                .build();
                
        logger.info("Sending UsersUpdateCommand: " + command.getId());
        return commandGateway.send(command);
    }

    @DeleteMapping("/delete/{id}")
    public CompletableFuture<Object> deleteUser(@PathVariable String id) {
        // Kiểm tra user có tồn tại không
        if (!usersRepos.existsById(id)) {
            return CompletableFuture.completedFuture("Error: User not found with ID: " + id);
        }
        
        UsersDeleteCommand command = UsersDeleteCommand.builder()
                .id(id)
                .build();
                
        logger.info("Sending UsersDeleteCommand: " + command.getId());
        return commandGateway.send(command);
    }
}
