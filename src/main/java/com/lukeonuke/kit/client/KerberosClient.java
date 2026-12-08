package com.lukeonuke.kit.client;

import com.lukeonuke.kit.common.service.ClientStateService;
import com.lukeonuke.kit.common.service.KerberosClientService;

import java.security.NoSuchAlgorithmException;

public class KerberosClient {
    public static void main(String[] args) throws NoSuchAlgorithmException {
        ClientStateService css = ClientStateService.getInstance();

        KerberosClientService.authentificationService("alice", "alice");

        // Drugi korak
        // ===========
        KerberosClientService.ticketGrantingService("bob");
        KerberosClientService.ticketGrantingService("mailbox");

    }
}

