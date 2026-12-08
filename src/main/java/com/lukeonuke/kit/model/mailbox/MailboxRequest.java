package com.lukeonuke.kit.model.mailbox;

import com.lukeonuke.kit.model.SignedMessage;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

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
        return new byte[0][];
    }
}
