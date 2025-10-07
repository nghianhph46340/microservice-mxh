package com.example.userservice.command.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UsersDeleteCommand {
    @TargetAggregateIdentifier
    private String id;
}
