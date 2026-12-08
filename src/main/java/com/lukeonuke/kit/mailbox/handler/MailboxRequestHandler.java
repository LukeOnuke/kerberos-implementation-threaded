package com.lukeonuke.kit.mailbox.handler;

import com.lukeonuke.kit.common.model.MailboxRequest;
import com.lukeonuke.kit.common.model.MailboxResponse;
import com.lukeonuke.kit.common.model.ServiceTicketModel;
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

        String username = mailboxRequest.getUser();
        final ClientStateService css = ClientStateService.getInstance();
        final byte[] ka = css.getKa();

        final ServiceTicketModel serviceTicket = om.readValue(CryptoService.decrypt(mailboxRequest.getTicket(), ka), ServiceTicketModel.class);
        if(!serviceTicket.verifyChecksum(ka)) throw new SecurityException("Invalid checksum!");
        if (!serviceTicket.isValid()) throw new SecurityException("Expired service ticket!");
        if (!username.equals(serviceTicket.getTargetUsername())) throw new SecurityException("Presented user does not own the service ticket!");

        final byte[] serviceKey = serviceTicket.getK_ab();

        CryptoService.ensureTimestampFresh(mailboxRequest.getTimestamp(), serviceKey);
        String targetUser = new String(CryptoService.decrypt(mailboxRequest.getTarget(), serviceKey));
        ArrayList<byte[]> messages = om.readValue(CryptoService.decrypt(mailboxRequest.getMessage(), serviceKey), new TypeReference<ArrayList<byte[]>>() {});

        MailboxResponse response = new MailboxResponse();
        PostOfficeService pos = PostOfficeService.getInstance();
        if(targetUser.equals(username)){ // Ako su target i username isti, vrati poruke korisnika
            response.setMail(pos.getPost(username));
        }else {
            pos.addPost(targetUser, messages);
            response.setMail(new ArrayList<>());
        }
        response.setTimestamp(CryptoService.generateTimestamp(serviceKey));
        response.generateChecksum(serviceKey);
        return null;
    }
}
