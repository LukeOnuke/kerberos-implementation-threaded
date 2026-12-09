package com.lukeonuke.kit.common.model;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;

public abstract class SignedMessage {
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    public byte[] checksum;

    /**
     * Podklase moraju da definisu sta se potpisuje od podataka kao niz nizova, gde svaki element je po polje.
     * <pre>
     * {@code
     *     @Override
     *     protected byte[][] payloadFields() {
     *         return new byte[][] {
     *             tgt,
     *             challengeResponse,
     *             utf8(username),
     *             utf8(targetUser)
     *         };
     *     }
     * }
     * </pre>
     */
    protected abstract byte[][] payloadFields();

    /**
     * Izracunava checksum iz definisanih polja i ubacuje ga u {@code this.checksum}.
     */
    public void generateChecksum(byte[] key) throws GeneralSecurityException {
        this.checksum = computeHmac(key);
    }

    /**
     * Izracunava checksum iz definisanih polja i poredi ga sa sacuvanim checksumom {@code this.checksum}.
     */
    public boolean verifyChecksum(byte[] key) throws GeneralSecurityException {
        if (this.checksum == null) {
            return false;
        }
        return MessageDigest.isEqual(this.checksum, computeHmac(key));
    }

    public void throwExceptionIfChecksumInvalid(byte[] key) throws SecurityException, GeneralSecurityException {
        if(!verifyChecksum(key)) throw new SecurityException("Invalid checksum!");
    }

    private byte[] computeHmac(byte[] key) throws GeneralSecurityException {
        if (key == null || key.length == 0) {
            throw new IllegalArgumentException("HMAC key must not be null or empty!");
        }

        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(new SecretKeySpec(key, HMAC_ALGORITHM));

        for (byte[] field : payloadFields()) {
            byte[] safeField = (field != null) ? field : new byte[0];
            mac.update(ByteBuffer.allocate(4).putInt(safeField.length).array());
            mac.update(safeField);
        }

        return mac.doFinal();
    }

    protected static byte[] utf8(String value) {
        return (value != null) ? value.getBytes(StandardCharsets.UTF_8) : new byte[0]; // UH, kakva dekadencija!
    }
}
