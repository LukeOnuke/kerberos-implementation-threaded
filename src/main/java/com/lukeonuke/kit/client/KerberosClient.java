package com.lukeonuke.kit.client;

import com.lukeonuke.kit.client.service.InboxService;
import com.lukeonuke.kit.client.service.MailService;
import com.lukeonuke.kit.common.service.ClientStateService;
import com.lukeonuke.kit.common.service.KerberosClientService;

import java.security.GeneralSecurityException;
import java.security.NoSuchAlgorithmException;

public class KerberosClient {
    public static void main(String[] args) throws GeneralSecurityException {
        ClientStateService css = ClientStateService.getInstance();

        KerberosClientService.authentificationService("alice", "alice");

        // Dobij inicialne potrebne kljuceve od KGS
        KerberosClientService.ticketGrantingService("bob");
        // Sistemski potreban kljuc za komunikaciju sa mailbox serverom
        KerberosClientService.ticketGrantingService("mailbox");

        System.out.println("Getting mail");
        MailService.getMail();
        System.out.println("Got mail mail");
        InboxService is = InboxService.getInstance();
        System.out.println(is);
        System.out.println("Sending mail");
        MailService.sendFullyPackagedMail("bob", "Gustavo message!");
        System.out.println("sent mail mail");    }
}

