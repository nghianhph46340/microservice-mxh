package com.example.userservice.query.projection;

import com.example.userservice.command.data.Users;
import com.example.userservice.command.data.UsersRepo;
import com.example.userservice.query.model.UserResponseModel;
import com.example.userservice.query.queries.FindUserQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserProjection {
    @Autowired
    private UsersRepo usersRepo;

    @QueryHandler
    public UserResponseModel handle(FindUserQuery query) {
        UserResponseModel model = new UserResponseModel();
        Users users = usersRepo.findById(query.getUserId()).orElse(null);

        if (users != null) {
            model.setUserId(users.getId());
            model.setUsername(users.getUsername());
            model.setEmail(users.getEmail());
            model.setFullName(users.getFull_name());
            model.setBio(users.getBio());
            model.setAvatarUrl(users.getAvatar_url());
            model.setCoverPhotoUrl(users.getCover_photo_url());
        }

        return model;
    }
}
