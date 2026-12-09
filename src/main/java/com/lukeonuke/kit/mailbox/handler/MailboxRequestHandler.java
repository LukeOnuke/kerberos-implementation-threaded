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

import java.util.ArrayList;

public class MailboxRequestHandler implements ServerRequestHandler<MailboxRequest, MailboxResponse> {
    @Override
    public MailboxResponse handle(MailboxRequest mailboxRequest) throws Exception {
        final ObjectMapper om = new ObjectMapper();

        String sender = mailboxRequest.getUser();
        final ClientStateService css = ClientStateService.getInstance();
        final byte[] ka = css.getKa();

        ServiceTicketModel serviceTicket = CryptoService.decryptObject(mailboxRequest.getTicket(), ka, ServiceTicketModel.class);
        serviceTicket.throwIfInvalid();

        byte[] serviceKey = serviceTicket.getK_ab();

        CryptoService.ensureTimestampFresh(mailboxRequest.getTimestamp(), serviceKey);
        String targetUser = CryptoService.decryptObject(mailboxRequest.getTarget(), serviceKey, String.class);
        ArrayList<byte[]> messages = om.readValue(CryptoService.decrypt(mailboxRequest.getMessage(), serviceKey), new TypeReference<ArrayList<byte[]>>() {});

        // Procesuiranje odgovora
        MailboxResponse response = new MailboxResponse();
        TicketResponseModel responseTicket = css.getTicket(sender); // Nabavi tiket (kljuc) za komunikaciju sa
                                                                    // posaljiocem zahteva.
        serviceKey = responseTicket.k_ab;                           // Nabavljeno

        PostOfficeService pos = PostOfficeService.getInstance();
        if(targetUser.equals(sender)){ // Ako su target i sender isti, vrati poruke korisnika
            response.setMail(pos.getPost(sender));
            System.out.println("REQ_GET_POST");
        }else {
            pos.addPost(targetUser, messages);
            response.setMail(new ArrayList<>());
            System.out.println("REQ_SET_POST");
        }
        response.setTimestamp(CryptoService.generateTimestamp(serviceKey)); // Postavi timestamp
        response.setTicket(responseTicket.serviceTicket);                   // Postavi tiket da bi primaoc ovog odgovora
                                                                            // znao kako da ga desifruje.
        response.generateChecksum(serviceKey);                              // Potpisi sa deljenim kljucem

        // Posalji odgovor
        System.out.println(om.writeValueAsString(response));
        return response;
    }
}
