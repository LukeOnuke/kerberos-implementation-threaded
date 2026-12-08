package com.lukeonuke.kit.common.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class ServiceTicketModel extends SignedMessage {
    private String targetUsername;
    private byte[] k_ab;
    private Instant issueTime;
    private Instant validUntil;

    public boolean isValid(){
        return Instant.now().isBefore(validUntil);
    }

    @Override
    protected byte[][] payloadFields() {
        return new byte[][]{
                utf8(targetUsername),
                k_ab,
                utf8(issueTime.toString()),
                utf8(validUntil.toString())
        };
    }
}
