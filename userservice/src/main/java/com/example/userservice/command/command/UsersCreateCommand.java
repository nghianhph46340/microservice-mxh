package com.example.userservice.command.command;

import java.time.LocalDateTime;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UsersCreateCommand {
    @TargetAggregateIdentifier
    private String id;
    private String username;
    private String email;
    private String password_hash;
    private String role;
    private boolean active;
    private String full_name;
    private String bio;
    private String avatar_url;
    private String cover_photo_url;
    private boolean email_verified;
    private LocalDateTime last_login_at;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;
}
