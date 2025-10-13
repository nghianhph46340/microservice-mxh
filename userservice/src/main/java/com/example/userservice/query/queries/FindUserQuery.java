package com.example.userservice.query.queries;

public class FindUserQuery {
    private String userId;

    public FindUserQuery(String userId) {
        this.userId = userId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
