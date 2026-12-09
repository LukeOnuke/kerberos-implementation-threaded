package com.lukeonuke.kit.client.service;

import com.lukeonuke.kit.client.model.InboxedMessageModel;
import com.lukeonuke.kit.common.model.*;
import com.lukeonuke.kit.common.service.ClientStateService;
import com.lukeonuke.kit.common.service.CryptoService;
import com.lukeonuke.kit.common.service.KerberosClientService;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.ArrayList;

public class MailService {
    public static final String host = "localhost";
    public static final int port = 5657;

    public static void sendFullyPackagedMail(String targetUsername, String mailText) throws GeneralSecurityException {
        final ObjectMapper om = new ObjectMapper();
        final ClientStateService css = ClientStateService.getInstance();
        TicketResponseModel ticket = css.getTicket(targetUsername);
        ArrayList<byte[]> list = new ArrayList<>();
        byte[] serviceKey = ticket.k_ab;
        MailModel mail = new MailModel(CryptoService.encryptObject(mailText, serviceKey), css.getUsername(), CryptoService.generateTimestamp(serviceKey), ticket.serviceTicket);
        mail.generateChecksum(serviceKey);
        list.add(om.writeValueAsBytes(mail));

        sendMail(targetUsername, list);
    }

    public static void sendMail(String targetUsername, ArrayList<byte[]> mail){
        KerberosClientService.sendRequest(host, port, (out, in) -> {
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
            out.write(om.writeValueAsString(new RequestModel(request, RequestModel.RequestType.MAILBOX)));

            // Procitaj odgovor
            in.readLine();
        });
    }

    public static void sendMailString(String targetUsername, ArrayList<String> mail){
        sendMail(targetUsername, new ArrayList<>( mail.stream().map(s -> s.getBytes(StandardCharsets.UTF_8)).toList() ));
    }

    public static void getMail(){
        KerberosClientService.sendRequest(host, port, (out, in) -> {
            final ClientStateService css = ClientStateService.getInstance();
            final String username = css.getUsername();
            final TicketResponseModel ticket = css.getTicket("mailbox");
            final ObjectMapper om = new ObjectMapper();

            // Konstruktuj zahtev
            MailboxRequest request = new MailboxRequest();
            final byte[] serviceKey = ticket.k_ab;
            System.out.println(serviceKey.length);
            request.setUser(username);
            request.setTarget(CryptoService.encryptObject(username, serviceKey));
            request.setTimestamp(CryptoService.generateTimestamp(serviceKey));
            request.setMessage(CryptoService.encryptObject(new ArrayList<>(), serviceKey));
            request.setTicket(CryptoService.encrypt(ticket.serviceTicket, serviceKey));
            request.generateChecksum(serviceKey);

            // Posalji zahtev
            out.write(om.writeValueAsString(new RequestModel(request, RequestModel.RequestType.MAILBOX)));

            MailboxResponse response = om.readValue(in.readLine(), MailboxResponse.class);
            if(!response.verifyChecksum(serviceKey)) throw new SecurityException("Invalid checksum!");
            response.getMail().forEach(bytes -> {
                MailModel mailModel = om.readValue(bytes, MailModel.class);
                String sender = mailModel.getSender();
                TicketResponseModel senderTicket = css.getTicket(sender);
                byte[] senderServiceKey = senderTicket.k_ab;
                try{
                    if(mailModel.verifyChecksum(senderServiceKey)) throw new SecurityException("Invalid checksum!");
                    CryptoService.ensureTimestampFresh(mailModel.getTimestamp(), senderServiceKey);
                    String message = new String(CryptoService.decrypt(mailModel.getMessage(), senderServiceKey));
                    Instant messageSentTime = CryptoService.decryptTimestamp(mailModel.getTimestamp(), senderServiceKey);

                    ServiceTicketModel decryptedServiceTicket = om.readValue(CryptoService.decrypt(mailModel.getTicket(), css.getKa()), ServiceTicketModel.class);
                    decryptedServiceTicket.throwExceptionIfChecksumInvalid(css.getKa());

                    if(decryptedServiceTicket.isValid() && decryptedServiceTicket.getUsername().equals(sender)) InboxService.getInstance().getInbox().push(new InboxedMessageModel(sender, message, messageSentTime));
                }catch (Exception ignored){

                }
            });
        });
    }
}
