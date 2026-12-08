package com.lukeonuke.kit.model;

import com.lukeonuke.kit.service.ClientStateService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

@NoArgsConstructor
@Getter
@AllArgsConstructor
public class RequestModel {
    public enum RequestType{
        AS,
        TGS
    }
    RequestType requestType;
    String requestBody;
}