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
        // Inicijalizuj potrebne utility-e i servise.
        final ObjectMapper om = new ObjectMapper();
        final ClientStateService css = ClientStateService.getInstance();
        ArrayList<byte[]> list = new ArrayList<>();

        // Dobij tiket za korisnika za koga je posta
        TicketResponseModel ticket = css.getTicket(targetUsername);

        // Kljuc!
        byte[] serviceKey = ticket.k_ab;
        // Napravi formatiranu postu
        MailModel mail = new MailModel(
                CryptoService.encryptObject(mailText, serviceKey),  // Sam tekst poste, sifrovano
                css.getUsername(),                                  // Korisnicko ime posaljioca poste.
                                                                    // TODO: Sifrovati korisnicko ime, curenje informacija
                CryptoService.generateTimestamp(serviceKey),        // Timestamp kada je poslato, sifrovan.
                ticket.serviceTicket                                // Servisni tiket, da bi primaoc mogao desifrovati.
        );
        mail.generateChecksum(serviceKey);                          // Potpisano servisnim kljucem sadrzanim u tiketu.
        list.add(om.writeValueAsBytes(mail));                       // Stavi u listu jer sam planirao iz nekog razloga
                                                                    // toliko u buducnost za ovako kratkotrajan projekat.

        sendMail(targetUsername, list);                             // Posalji postu! Sad je to problem nizeg nivoa
                                                                    // abstrakcije :)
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
            request.setMessage(CryptoService.encryptObject(mail, serviceKey));
            request.setTicket(ticket.serviceTicket);
            request.generateChecksum(serviceKey);

            // Posalji zahtev
            out.println(om.writeValueAsString(new RequestModel(request, RequestModel.RequestType.MAILBOX)));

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

            // Konstruktuj zahtev mailbox-u
            MailboxRequest request = new MailboxRequest();
            byte[] serviceKey = ticket.k_ab; // Kljuc za komunikaciju izmedju mailbox-a i klijenta
            request.setUser(username); // Postavi sebe korisnika zahteva
            request.setTarget(CryptoService.encryptObject(username, serviceKey));   // Postavi sebe kao primaoca poste
                                                                                    // da bi dobio svoju postu od servera.
            request.setTimestamp(CryptoService.generateTimestamp(serviceKey));      // Postavi sifrovan timestamp.
            request.setMessage(CryptoService.encryptObject(new ArrayList<>(), serviceKey)); //Postavi poruku
            request.setTicket(ticket.serviceTicket);                                // Stavi svoj tiket(user, mailbox)
            request.generateChecksum(serviceKey);                                   // Potpisi sa medjusobnim kljucem.

            // Posalji ispravno formatiran zahtev
            out.println(om.writeValueAsString(new RequestModel(request, RequestModel.RequestType.MAILBOX)));

            // Procitaj odgovor
            MailboxResponse response = om.readValue(in.readLine(), MailboxResponse.class);
            // Desifruj i proveri servisni tiket
            ServiceTicketModel responseTicket = CryptoService.decryptObject(response.getTicket(), css.getKa(), ServiceTicketModel.class);
            responseTicket.throwIfInvalid();
            // izvuci servisni kljuc iz tiketa
            serviceKey = responseTicket.getK_ab();
            // Overi potpis odgovora
            if(!response.verifyChecksum(serviceKey)) throw new SecurityException("Invalid checksum!");
            response.getMail().forEach(bytes -> {
                MailModel mailModel = om.readValue(bytes, MailModel.class);
                String sender = mailModel.getSender();
                try{
                    // Uzmi service ticket is poste
                    ServiceTicketModel decryptedServiceTicket = CryptoService.decryptObject(mailModel.getTicket(), css.getKa(), ServiceTicketModel.class);
                    // Osiguraj se da je tiket validan
                    decryptedServiceTicket.throwIfInvalid();
                    // Kesiraj kljuc
                    byte[] senderServiceKey = decryptedServiceTicket.getK_ab();

                    // Proveri potpis poste
                    mailModel.throwExceptionIfChecksumInvalid(senderServiceKey);
                    // Osiguraj se da je timestamp svez
                    CryptoService.ensureTimestampFresh(mailModel.getTimestamp(), senderServiceKey);
                    // Desifruj sifrovan deo poste
                    String message = new String(CryptoService.decrypt(mailModel.getMessage(), senderServiceKey));
                    Instant messageSentTime = CryptoService.decryptTimestamp(mailModel.getTimestamp(), senderServiceKey);

                    // Da li je posaljioc stvarno onaj koji tvrdi da jeste?
                    if(decryptedServiceTicket.getUsername().equals(sender))
                        // Ako jeste, onda dodaj poruke u queue za citanje.
                        InboxService.getInstance().getInbox().push(new InboxedMessageModel(sender, message, messageSentTime));
                }catch (Exception ex){
                    System.err.println("MailService#getMail() encountered an error whilst decrypting individual mail!  " + ex.getMessage());
                }
            });
        });
    }
}
