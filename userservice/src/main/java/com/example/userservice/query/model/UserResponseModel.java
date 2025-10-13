package com.example.userservice.query.model;

import lombok.Data;

@Data
public class UserResponseModel {
    private String userId;
    private String username;
    private String email;
    private String fullName;
    private String bio;
    private String avatarUrl;
    private String coverPhotoUrl;
}
