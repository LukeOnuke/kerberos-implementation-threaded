package com.lukeonuke.kit.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class ServiceTicketModel {
    private String otherUsername;
    private byte[] k_ab;
    private Instant issueTime;
}
