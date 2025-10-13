package com.example.userservice.query.controller;

import com.example.userservice.query.model.UserResponseModel;
import com.example.userservice.query.queries.FindUserQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserQueryController {
    @Autowired
    private QueryGateway queryGateway;

    @GetMapping("/{userId}")
    public UserResponseModel getUserDetail(@PathVariable String userId) {
        FindUserQuery findUserQuery = new FindUserQuery(userId);
        return queryGateway.query(findUserQuery, ResponseTypes.instanceOf(UserResponseModel.class)).join();
    }
}
