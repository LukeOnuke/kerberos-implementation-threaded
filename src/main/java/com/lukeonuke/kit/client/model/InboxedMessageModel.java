package com.lukeonuke.kit.client.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@AllArgsConstructor
@Getter
public class InboxedMessageModel {
    private final String sender;
    private final String message;
    private final Instant timestamp;
}
