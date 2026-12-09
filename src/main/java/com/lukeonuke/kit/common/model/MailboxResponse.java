package com.lukeonuke.kit.common.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MailboxResponse extends SignedMessage {
    byte[] timestamp;
    ArrayList<byte[]> mail;
    byte[] ticket;
    @Override
    protected byte[][] payloadFields() {
        return new byte[][]{
                timestamp,
                ticket
        };
    }
}
