package com.lukeonuke.kit.mailbox;

import com.lukeonuke.kit.common.model.MailboxRequest;
import com.lukeonuke.kit.common.model.RequestModel;
import com.lukeonuke.kit.common.model.TGTRequestModel;
import com.lukeonuke.kit.common.model.TicketRequestModel;
import com.lukeonuke.kit.common.service.ClientStateService;
import com.lukeonuke.kit.common.service.KerberosClientService;
import com.lukeonuke.kit.common.service.SocketServerService;
import com.lukeonuke.kit.mailbox.handler.MailboxRequestHandler;
import com.lukeonuke.kit.server.handler.ASRequestHandler;
import com.lukeonuke.kit.server.handler.TGSRequestHandler;
import tools.jackson.databind.ObjectMapper;

import java.security.NoSuchAlgorithmException;
import java.util.Objects;

public class Mailbox {
    public static void main(String[] args) throws NoSuchAlgorithmException {
        ObjectMapper om = new ObjectMapper();

        // Iniciajizuj potrebne servise
        ClientStateService css = ClientStateService.getInstance();

        // Uloguj se u kerberos kao mailbox sistemski korisnik
        KerberosClientService.authentificationService("mailbox", "mailbox");

        // Inicializuj handlere
        final MailboxRequestHandler mailboxRequestHandler = new MailboxRequestHandler();

        SocketServerService.startServer(5657, (in, out) -> {
            String requestString = null;
            try {
                requestString = in.readLine();
                RequestModel request = om.readValue(requestString, RequestModel.class);
                System.out.println(requestString);

                if (Objects.requireNonNull(request.getRequestType()) == RequestModel.RequestType.MAILBOX) {
                    out.println(
                            om.writeValueAsString(
                                    mailboxRequestHandler.handle(
                                            om.readValue(request.getRequestBody(), MailboxRequest.class)
                                    )
                            )
                    );
                }
            } catch (Exception e) {
                System.err.println("=> Internal server error " + e.getClass().getCanonicalName() + ": " + e.getMessage());
                System.err.println("Full requestString: " + requestString);
            }
        });
    }
}
