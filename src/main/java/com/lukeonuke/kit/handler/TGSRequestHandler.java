package com.lukeonuke.kit.handler;

import com.lukeonuke.kit.model.*;
import com.lukeonuke.kit.service.ConfigurationService;
import com.lukeonuke.kit.service.CryptoService;
import com.lukeonuke.kit.service.UserService;
import tools.jackson.databind.ObjectMapper;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.EventListener;

public class TGSRequestHandler implements ServerRequestHandler<TicketRequestModel, TicketResponseModel> {
    @Override
    public TicketResponseModel handle(TicketRequestModel ticketRequest) throws Exception {
        ConfigurationService cs = ConfigurationService.getInstance();
        ObjectMapper om = new ObjectMapper();
        IdentityModel identity = om.readValue(CryptoService.decrypt(ticketRequest.tgt, cs.getKKDCPassword()), IdentityModel.class);

        Instant timestamp = Instant.parse(new String(CryptoService.decrypt(ticketRequest.challengeResponse, identity.getSa())));
        if(Duration.between(timestamp, Instant.now()).abs().compareTo(Duration.ofMillis(200)) < 1){
            // Sesijski kljuc za alisu i boba
            byte[] k_ab = CryptoService.generateRandomArray(16);
            // Tiket za boba
            ServiceTicketModel serviceTicket = new ServiceTicketModel(identity.getUserName(), k_ab, Instant.now());
            //  Bobov kljuc
            UserService us = UserService.getInstance();
            UserModel bob = us.getUser(ticketRequest.username);
            if(bob == null) throw new SecurityException("User with username " + ticketRequest.username + " doesnt exist");
            byte[] kb = bob.getPasswordHash();
            // Posalji odgovor sa tiketom za boba i sesijskim kljucem izmedju boba i alise

            return new TicketResponseModel(
                            CryptoService.encrypt(om.writeValueAsBytes(serviceTicket), kb),
                            CryptoService.encrypt(k_ab, identity.getSa())
                    );

        }
        return null;
    }
}
