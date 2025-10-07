package com.example.userservice.command.aggregate;

import java.time.LocalDateTime;
import java.util.logging.Logger;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.springframework.beans.BeanUtils;

import com.example.userservice.command.command.UsersCreateCommand;
import com.example.userservice.command.command.UsersDeleteCommand;
import com.example.userservice.command.command.UsersUpdateCommand;
import com.example.userservice.command.event.UsersCreateEvent;
import com.example.userservice.command.event.UsersDeleteEvent;
import com.example.userservice.command.event.UsersUpdateEvent;

@Aggregate
public class UsersAggregate {
    private static final Logger logger = Logger.getLogger(UsersAggregate.class.getName());
    @AggregateIdentifier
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

    public UsersAggregate() {
        // Default constructor for Axon
    }

    @CommandHandler
    public UsersAggregate(UsersCreateCommand command) {
        if (command.getUsername() == null || command.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        if (command.getEmail() == null || command.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        UsersCreateEvent usersCreateEvent = new UsersCreateEvent();
        BeanUtils.copyProperties(command, usersCreateEvent);
        AggregateLifecycle.apply(usersCreateEvent);
    }

    @CommandHandler
    public void handle(UsersUpdateCommand command) {
        // Validation cho update command
        if (command.getId() == null || command.getId().isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty for update");
        }
        
        // Validate email format nếu có update email
        if (command.getEmail() != null && !command.getEmail().isBlank()) {
            if (!command.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new IllegalArgumentException("Invalid email format");
            }
        }
        
        // Validate username nếu có update username
        if (command.getUsername() != null && !command.getUsername().isBlank()) {
            if (command.getUsername().length() < 3) {
                throw new IllegalArgumentException("Username must be at least 3 characters");
            }
        }
        
        UsersUpdateEvent usersUpdateEvent = new UsersUpdateEvent();
        BeanUtils.copyProperties(command, usersUpdateEvent);
        AggregateLifecycle.apply(usersUpdateEvent);
    }

    @CommandHandler
    public void handle(UsersDeleteCommand command) {
        UsersDeleteEvent usersDeleteEvent = new UsersDeleteEvent();
        BeanUtils.copyProperties(command, usersDeleteEvent);
        AggregateLifecycle.apply(usersDeleteEvent);
    }

    @EventSourcingHandler
    public void on(UsersCreateEvent event) {
        this.id = event.getId();
        this.username = event.getUsername();
        this.email = event.getEmail();
        this.password_hash = event.getPassword_hash();
        this.role = event.getRole();
        this.active = event.isActive();
        this.full_name = event.getFull_name();
        this.bio = event.getBio();
        this.avatar_url = event.getAvatar_url();
        this.cover_photo_url = event.getCover_photo_url();
        this.email_verified = event.isEmail_verified();
        this.last_login_at = event.getLast_login_at();
        this.created_at = event.getCreated_at();
        this.updated_at = event.getUpdated_at();
    }


    @EventSourcingHandler
    public void on(UsersUpdateEvent event) {
        this.id = event.getId();
        if (event.getUsername() != null) this.username = event.getUsername();
        if (event.getEmail() != null) this.email = event.getEmail();
        if (event.getPassword_hash() != null) this.password_hash = event.getPassword_hash();
        if (event.getRole() != null) this.role = event.getRole();
        this.active = event.isActive();
        if (event.getFull_name() != null) this.full_name = event.getFull_name();
        if (event.getBio() != null) this.bio = event.getBio();
        if (event.getAvatar_url() != null) this.avatar_url = event.getAvatar_url();
        if (event.getCover_photo_url() != null) this.cover_photo_url = event.getCover_photo_url();
        this.email_verified = event.isEmail_verified();
        if (event.getLast_login_at() != null) this.last_login_at = event.getLast_login_at();
        this.updated_at = event.getUpdated_at();
    }

    @EventSourcingHandler
    public void on(UsersDeleteEvent event) {
        this.id = event.getId();
    }

}
