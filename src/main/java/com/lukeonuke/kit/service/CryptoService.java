package com.lukeonuke.kit.service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;

public class CryptoService {
    public static byte[] generateRandomArray(int len){
        SecureRandom secureRandom = new SecureRandom();
        byte[] array = new byte[len];
        secureRandom.nextBytes(array);
        return array;
    }

    /**
     * Encrypts plaintext using AES-128 in ECB mode (no IV, no auth tag).
     *
     * @param plaintext The data to encrypt.
     * @param key       A 16-byte (128-bit) AES key.
     * @return The raw encrypted byte array.
     * @throws GeneralSecurityException If encryption fails.
     */
    public static byte[] encrypt(byte[] plaintext, byte[] key) throws GeneralSecurityException {
        if (key == null || key.length != 16) {
            throw new IllegalArgumentException("AES-128 requires a 16-byte (128-bit) key.");
        }

        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        SecretKeySpec keySpec = new SecretKeySpec(key, "AES");
        cipher.init(Cipher.ENCRYPT_MODE, keySpec);

        return cipher.doFinal(plaintext);
    }

    /**
     * Decrypts ciphertext using AES-128 in ECB mode.
     *
     * @param ciphertext The encrypted byte array.
     * @param key        The same 16-byte (128-bit) AES key used for encryption.
     * @return The original decrypted byte array.
     * @throws GeneralSecurityException If decryption fails or the key is wrong.
     */
    public static byte[] decrypt(byte[] ciphertext, byte[] key) throws GeneralSecurityException {
        if (key == null || key.length != 16) {
            throw new IllegalArgumentException("AES-128 requires a 16-byte (128-bit) key.");
        }

        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        SecretKeySpec keySpec = new SecretKeySpec(key, "AES");
        cipher.init(Cipher.DECRYPT_MODE, keySpec);

        return cipher.doFinal(ciphertext);
    }
}
