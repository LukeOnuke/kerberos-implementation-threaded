package com.lukeonuke.kit.common.service;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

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

    public static byte[] encryptObject(Object plaintext, byte[] key) throws GeneralSecurityException {
        final ObjectMapper om = new ObjectMapper();
        return encrypt(om.writeValueAsBytes(plaintext), key);
    }

    public static  <T> T decryptObject(byte[] cyphertext, byte[] key, Class<T> valueType) throws GeneralSecurityException {
        final ObjectMapper om = new ObjectMapper();
        return om.readValue(CryptoService.decrypt(cyphertext, key), valueType);
    }

    public static  <T> T decryptObject(byte[] cyphertext, byte[] key, TypeReference<T> valueTypeRef) throws GeneralSecurityException {
        final ObjectMapper om = new ObjectMapper();
        return om.readValue(CryptoService.decrypt(cyphertext, key), valueTypeRef);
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

    /**
     * Hashuj pasword otvorenog teksta.
     * @param password Password otvorenog teksta.
     * @return byte[] hashovan password.
     * @throws NoSuchAlgorithmException Ako hashing algoritam ne postoji.
     */
    public static byte[] hashPassword(String password) throws NoSuchAlgorithmException {
        final MessageDigest md = MessageDigest.getInstance("MD5");
        return md.digest(password.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Baci exception ako je sifrovan timestamp bajat (stariji od jednog minuta).
     * @param providedTimestamp Sifrovan timestamp.
     * @param key Kljuc sa kojim je sifrovan timestamp.
     * @throws GeneralSecurityException Ako je timestamp mator, kljuc neispravan ili providedTimestamp menjan.
     */
    public static void ensureTimestampFresh(byte[] providedTimestamp, byte[] key) throws GeneralSecurityException {
        if(Duration.between(decryptTimestamp(providedTimestamp, key), Instant.now()).abs().compareTo(Duration.ofMinutes(1)) > 0)
            throw new SecurityException("Timestamp too old.");
    }

    /**
     * Generisi sifrovan timestamp ovoga trenutka.
     * @param key Kljuc sa kojim da se sifruje timestamp.
     * @return byte[] sifrovan timestamp
     * @throws GeneralSecurityException Ako je nesto poslo po zlu pri sifrovanju, koristi se
     * {@link CryptoService#encrypt(byte[] plaintext, byte[] key)}.
     */
    public static byte[] generateTimestamp(byte[] key) throws GeneralSecurityException {
        final ObjectMapper om = new ObjectMapper();
        return CryptoService.encrypt(om.writeValueAsBytes(Instant.now()), key);
    }

    public static Instant decryptTimestamp(byte[] providedTimestamp,byte[] key) throws GeneralSecurityException{
        final ObjectMapper om = new ObjectMapper();
        return om.readValue(CryptoService.decrypt(providedTimestamp, key), Instant.class);
    }
}
