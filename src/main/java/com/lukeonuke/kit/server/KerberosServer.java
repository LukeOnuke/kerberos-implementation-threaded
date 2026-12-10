package com.lukeonuke.kit.server;

import com.lukeonuke.kit.common.service.SocketServerService;
import com.lukeonuke.kit.server.handler.ASRequestHandler;
import com.lukeonuke.kit.server.handler.TGSRequestHandler;
import com.lukeonuke.kit.common.model.RequestModel;
import com.lukeonuke.kit.common.model.TGTRequestModel;
import com.lukeonuke.kit.common.model.TicketRequestModel;
import com.lukeonuke.kit.server.service.ConfigurationService;
import tools.jackson.databind.ObjectMapper;

import java.util.Objects;

public class KerberosServer {
    public static void main(String[] args) {
        int port = 5656;
        final ObjectMapper om = new ObjectMapper();
        ConfigurationService.getInstance();

        // Inicijalizuj handlere za upite
        final ASRequestHandler asRequestHandler = new ASRequestHandler();
        final TGSRequestHandler tgsRequestHandler = new TGSRequestHandler();

        // Pokreni server
        SocketServerService.startServer(port, (in, out) -> {
            String requestString = null;
            try {
                // Procitaj zahtev
                requestString = in.readLine();
                if(Objects.isNull(requestString)) return;
                RequestModel request = om.readValue(requestString, RequestModel.class);
                System.out.println("Received request " + request.getRequestType());

                // Prosledi zahtev handleru
                switch (request.getRequestType()) {
                    case KERBEROS_AS -> {
                        TGTRequestModel tgtRequest = om.readValue(request.getRequestBody(), TGTRequestModel.class);
                        out.println(om.writeValueAsString( asRequestHandler.handle(tgtRequest) ));
                    }
                    case KERBEROS_TGS -> {
                        TicketRequestModel ticketRequest = om.readValue(request.getRequestBody(), TicketRequestModel.class);
                        out.println(om.writeValueAsString( tgsRequestHandler.handle(ticketRequest) ));
                    }
                }
            } catch (Exception e) {
                System.err.println("=> Internal server error " + e.getClass().getCanonicalName() + ": " + e.getMessage());
                System.err.println("Full requestString: " + requestString);
            }
        });
    }

}
