package com.lukeonuke.kit.model.mailbox;

import com.lukeonuke.kit.model.SignedMessage;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MailboxResponse extends SignedMessage {
    byte[] timestamp;
    byte[] mail;
    @Override
    protected byte[][] payloadFields() {
        return new byte[][]{
                timestamp
        };
    }
}
