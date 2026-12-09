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

        System.out.println("Getting mail");
        MailService.getMail();
        InboxService is = InboxService.getInstance();
        LinkedList<InboxedMessageModel> inbox = is.getInbox();
        while(!inbox.isEmpty()){
            InboxedMessageModel message = inbox.pop();
            System.out.println(message.getMessage());
        }
        System.out.println("Got mail");
        System.out.println("Send mail to?");
        MailService.sendFullyPackagedMail(scanner.nextLine(), "Gustavo message!");
        System.out.println("sent mail mail");    }
}

