package com.lukeonuke.kit.common.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MailModel extends SignedMessage{
    private byte[] message;
    private String sender;
    private byte[] timestamp;
    private byte[] ticket;
    @Override
    protected byte[][] payloadFields() {
        return new byte[][]{
                message,
                utf8(sender),
                timestamp,
                ticket
        };
    }
}
