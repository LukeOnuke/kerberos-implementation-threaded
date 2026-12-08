package com.lukeonuke.kit.service;

import com.lukeonuke.kit.model.RequestModel;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

public class IntegrityService {
    public static byte[] getChecksum(byte[] key, byte[]... fields) throws InvalidKeyException, NoSuchAlgorithmException {
        final String ALGORITHM = "HmacSHA256";

        Mac sha256_HMAC = Mac.getInstance(ALGORITHM);
        SecretKeySpec secret_key = new SecretKeySpec(key, ALGORITHM);
        sha256_HMAC.init(secret_key);

        for(byte[] field : fields){
            sha256_HMAC.update(field);
        }

        return sha256_HMAC.doFinal();
    }
}
