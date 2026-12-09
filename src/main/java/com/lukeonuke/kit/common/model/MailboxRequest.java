package com.lukeonuke.kit.common.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class MailboxRequest extends SignedMessage {
    private String user;
    private byte[] target;
    private byte[] message;
    private byte[] timestamp;
    private byte[] ticket;
    @Override
    protected byte[][] payloadFields() {
        return new byte[][]{
                utf8(user),
                target,
                message,
                timestamp,
                ticket
        };
    }
}
