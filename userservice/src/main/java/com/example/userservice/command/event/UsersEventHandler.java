package com.example.userservice.command.event;

import java.util.logging.Logger;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.userservice.command.data.Users;
import com.example.userservice.command.data.UsersRepo;

@Component
public class UsersEventHandler {
    private static final Logger logger = Logger.getLogger(UsersEventHandler.class.getName());
    @Autowired
    private UsersRepo usersRepo;

    @EventHandler
    public void on(UsersCreateEvent event) {
        logger.info("Handling UsersCreateEvent: " + event.getId());
        Users users = new Users();
        BeanUtils.copyProperties(event, users);
        usersRepo.save(users);
    }

    @EventHandler
    public void on(UsersUpdateEvent event) {
        usersRepo.findById(event.getId()).ifPresent(users -> {
            if (event.getUsername() != null) users.setUsername(event.getUsername());
            if (event.getEmail() != null) users.setEmail(event.getEmail());
            if (event.getPassword_hash() != null) users.setPassword_hash(event.getPassword_hash());
            if (event.getRole() != null) users.setRole(event.getRole());
            users.setActive(event.isActive());
            if (event.getFull_name() != null) users.setFull_name(event.getFull_name());
            if (event.getBio() != null) users.setBio(event.getBio());
            if (event.getAvatar_url() != null) users.setAvatar_url(event.getAvatar_url());
            if (event.getCover_photo_url() != null) users.setCover_photo_url(event.getCover_photo_url());
            users.setEmail_verified(event.isEmail_verified());
            if (event.getLast_login_at() != null) users.setLast_login_at(event.getLast_login_at());
            if (event.getUpdated_at() != null) users.setUpdated_at(event.getUpdated_at());
            
            usersRepo.save(users);
            logger.info("User updated: " + users.getId());
        });
    }
    @EventHandler
    public void on(UsersDeleteEvent event) {
        Users users = usersRepo.findById(event.getId()).orElse(null);
        if (users != null && users.getId() != null) {
            usersRepo.delete(users);
        }
    }

}
