package com.lukeonuke.kit.common.service;

import com.lukeonuke.kit.common.model.TGTResponseModel;
import com.lukeonuke.kit.common.model.TicketResponseModel;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;

public class ClientStateService {
    // Izgradnja singleton-a.
    public static ClientStateService instance;
    public ClientStateService() {
    }
    public static ClientStateService getInstance() {
        if(instance == null) instance = new ClientStateService();
        return instance;
    }

    @Getter
    @Setter
    private String username;

    private final HashMap<String, TicketResponseModel> ticketBase = new HashMap<>();
    public TicketResponseModel getTicket(String username){
        TicketResponseModel model = ticketBase.get(username);
        if (model == null) {
            KerberosClientService.ticketGrantingService(username);
            return ticketBase.get(username);
        }
        return model;
    }
    public void addTicket(String username, TicketResponseModel ticket){
        ticketBase.put(username, ticket);
    }

    @Getter
    @Setter
    private TGTResponseModel tgt = null;

    @Getter
    @Setter
    private byte[] sa;

    @Getter
    @Setter
    private byte[] ka;
}
