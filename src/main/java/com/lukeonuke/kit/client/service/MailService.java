package com.lukeonuke.kit.client.service;

import com.lukeonuke.kit.common.model.MailboxRequest;
import com.lukeonuke.kit.common.model.MailboxResponse;
import com.lukeonuke.kit.common.model.TicketResponseModel;
import com.lukeonuke.kit.common.service.ClientStateService;
import com.lukeonuke.kit.common.service.CryptoService;
import com.lukeonuke.kit.common.service.KerberosClientService;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class MailService {
    public static final String host = "localhost";
    public static final int port = 5657;

    public static void sendMail(String targetUsername, ArrayList<byte[]> mail){
        KerberosClientService.sendRequest("localhost", 5657, (out, in) -> {
            final ClientStateService css = ClientStateService.getInstance();
            final TicketResponseModel ticket = css.getTicket("mailbox");
            if(ticket == null) return;
            final TicketResponseModel targetTicket = css.getTicket(targetUsername);
            if(targetTicket == null) return;
            final ObjectMapper om = new ObjectMapper();

            // Konstruktuj zahtev
            MailboxRequest request = new MailboxRequest();
            final byte[] serviceKey = ticket.k_ab;
            request.setUser(css.getUsername());
            request.setTarget(CryptoService.encryptObject(targetUsername, serviceKey));
            request.setTimestamp(CryptoService.generateTimestamp(serviceKey));
            request.setMessage(CryptoService.encryptObject(mail, targetTicket.k_ab));
            request.setTicket(ticket.serviceTicket);
            request.generateChecksum(serviceKey);

            // Posalji zahtev
            out.write(om.writeValueAsString(request));

            // Procitaj odgovor
            in.readLine();
        });
    }

    public static void sendMailString(String targetUsername, ArrayList<String> mail){
        sendMail(targetUsername, new ArrayList<>( mail.stream().map(s -> s.getBytes(StandardCharsets.UTF_8)).toList() ));
    }

    public static void getMail(){
        KerberosClientService.sendRequest("localhost", 5657, (out, in) -> {
            final ClientStateService css = ClientStateService.getInstance();
            final String username = css.getUsername();
            final TicketResponseModel ticket = css.getTicket(username);
            final ObjectMapper om = new ObjectMapper();

            // Konstruktuj zahtev
            MailboxRequest request = new MailboxRequest();
            final byte[] serviceKey = ticket.k_ab;
            request.setUser(username);
            request.setTarget(CryptoService.encryptObject(username, serviceKey));
            request.setTimestamp(CryptoService.generateTimestamp(serviceKey));
            request.setMessage(CryptoService.encryptObject(new ArrayList<>(), serviceKey));
            request.setTicket(ticket.serviceTicket);
            request.generateChecksum(serviceKey);

            // Posalji zahtev
            out.write(om.writeValueAsString(request));

            MailboxResponse response = om.readValue(in.readLine(), MailboxResponse.class);
            if(!response.verifyChecksum(serviceKey)) throw new SecurityException("Invalid checksum!");
            response.getMail().forEach(bytes -> {

            });
        });
    }
}
