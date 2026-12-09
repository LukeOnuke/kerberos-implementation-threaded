package com.lukeonuke.kit.common.model;

import com.lukeonuke.kit.common.service.ClientStateService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.security.GeneralSecurityException;
import java.time.Instant;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class ServiceTicketModel extends SignedMessage {
    private String username;
    private byte[] k_ab;
    private Instant issueTime;
    private Instant validUntil;

    public boolean isTimeValid(){
        return Instant.now().isBefore(validUntil) && issueTime.isBefore(Instant.now());
    }

    public void throwIfInvalid() throws GeneralSecurityException {
        final ClientStateService css = ClientStateService.getInstance();
        throwExceptionIfChecksumInvalid(css.getKa());
        if(!isTimeValid()) throw new SecurityException("Stale ticket!");
    }

    @Override
    protected byte[][] payloadFields() {
        return new byte[][]{
                utf8(username),
                k_ab,
                utf8(issueTime.toString()),
                utf8(validUntil.toString())
        };
    }
}
