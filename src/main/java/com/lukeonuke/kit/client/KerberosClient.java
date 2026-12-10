package com.lukeonuke.kit.client;

import com.lukeonuke.kit.client.model.InboxedMessageModel;
import com.lukeonuke.kit.client.service.InboxService;
import com.lukeonuke.kit.client.service.MailService;
import com.lukeonuke.kit.common.model.MailModel;
import com.lukeonuke.kit.common.service.ClientStateService;
import com.lukeonuke.kit.common.service.KerberosClientService;

import java.security.GeneralSecurityException;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedList;
import java.util.Scanner;

public class KerberosClient {
    public static void main(String[] args) throws GeneralSecurityException {
        ClientStateService css = ClientStateService.getInstance();
        Scanner scanner = new Scanner(System.in);
        System.out.println("Username");
        String username = scanner.nextLine();
        System.out.println("Password");
        String password = scanner.nextLine();
        KerberosClientService.authentificationService(username, password);

        System.out.println("Fetching mail...");
        MailService.getMail();
        System.out.println("Fetched mail!");
        System.out.println("[=====================]");
        InboxService is = InboxService.getInstance();
        LinkedList<InboxedMessageModel> inbox = is.getInbox();
        if (inbox.isEmpty()) System.out.println("No new messages!");
        while(!inbox.isEmpty()){
            InboxedMessageModel message = inbox.pop();
            System.out.println("MESSAGE BEGIN at " + message.getTimestamp() + " from " + message.getSender());
            System.out.println(message.getMessage());
            System.out.println("MESSAGE END");
            System.out.println();
        }
        System.out.println("[=====================]");

        System.out.println("Send mail to?");
        String recipient = scanner.nextLine();
        System.out.println("Mail content (must be one line)");
        String message = scanner.nextLine();
        MailService.sendFullyPackagedMail(recipient, message);
        System.out.println("Sent message \"" + message +"\" to " + recipient + "@localhost");
        System.out.println("Exiting!");
    }
}

