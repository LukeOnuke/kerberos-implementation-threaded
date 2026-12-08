package com.lukeonuke.kit;

import com.lukeonuke.kit.model.*;
import com.lukeonuke.kit.service.ClientStateService;
import com.lukeonuke.kit.service.CryptoService;
import com.lukeonuke.kit.service.KerberosClientService;
import com.lukeonuke.kit.service.TextService;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;

public class KerberosClient {
    public static void main(String[] args) throws NoSuchAlgorithmException {
        KerberosClientService.authentificationService("alice", "alice");

        // Drugi korak
        // ===========
        KerberosClientService.ticketGrantingService("bob");
        KerberosClientService.ticketGrantingService("mailbox");
    }
}

