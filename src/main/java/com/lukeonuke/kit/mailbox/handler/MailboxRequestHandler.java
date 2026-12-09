package com.lukeonuke.kit.mailbox.handler;

import com.lukeonuke.kit.common.model.MailboxRequest;
import com.lukeonuke.kit.common.model.MailboxResponse;
import com.lukeonuke.kit.common.model.ServiceTicketModel;
import com.lukeonuke.kit.common.model.TicketResponseModel;
import com.lukeonuke.kit.common.service.ClientStateService;
import com.lukeonuke.kit.common.service.CryptoService;
import com.lukeonuke.kit.mailbox.service.PostOfficeService;
import com.lukeonuke.kit.server.handler.ServerRequestHandler;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.ArrayList;

public class MailboxRequestHandler implements ServerRequestHandler<MailboxRequest, MailboxResponse> {
    @Override
    public MailboxResponse handle(MailboxRequest mailboxRequest) throws Exception {
        final ObjectMapper om = new ObjectMapper();
        final ClientStateService css = ClientStateService.getInstance();
        final byte[] ka = css.getKa();

        // Nabavi servisni tiket i osiguraj se da je ispravan
        ServiceTicketModel serviceTicket = CryptoService.decryptObject(mailboxRequest.getTicket(), ka, ServiceTicketModel.class);
        serviceTicket.throwIfInvalid();

        // Nabavi korisnicko ime i autentifikuj ga da je ispravno, osiguravajuci vezivanje identiteta
        String sender = serviceTicket.getUsername();
        if(sender == null || !sender.equals(mailboxRequest.getUser())) throw new SecurityException("Ticket identity mismatch!");

        // Nabavi servisni kljuc
        final byte[] serviceKey = serviceTicket.getK_ab();

        // Overi svezinu zahteva
        CryptoService.ensureTimestampFresh(mailboxRequest.getTimestamp(), serviceKey);
        String targetUser = CryptoService.decryptObject(mailboxRequest.getTarget(), serviceKey, String.class);
        ArrayList<byte[]> messages = om.readValue(CryptoService.decrypt(mailboxRequest.getMessage(), serviceKey), new TypeReference<ArrayList<byte[]>>() {});

        // Nabavi timestamp zahteva
        Instant timestamp = CryptoService.decryptTimestamp(mailboxRequest.getTimestamp(), serviceKey);

        // Procesuiranje odgovora
        MailboxResponse response = new MailboxResponse();

        // Izvrsi zahtevanu radnju
        PostOfficeService pos = PostOfficeService.getInstance();
        if(targetUser.equals(sender)){ // Ako su target i sender isti, vrati poruke korisnika
            response.setMail(pos.getPost(sender));
            System.out.println("REQ_GET_POST");
        }else {
            pos.addPost(targetUser, messages);
            response.setMail(new ArrayList<>());
            System.out.println("REQ_SET_POST");
        }
        // Postavi timestamp+1ms da bi authentifikovao odgovor
        response.setTimestamp(CryptoService.encryptObject(timestamp.plusMillis(1), serviceKey));
        response.generateChecksum(serviceKey);          // Potpisi sa deljenim kljucem

        // Posalji odgovor
        System.out.println(om.writeValueAsString(response));
        return response;
    }
}
