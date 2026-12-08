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
        byte[] sa = identity.getSa();
        if(!ticketRequest.verifyChecksum(sa)) throw new SecurityException("Invalid checksum");
        if(Instant.now().isAfter(identity.getValidUntil())) throw new SecurityException("TGT identity expired");

        Instant timestamp = Instant.parse(new String(CryptoService.decrypt(ticketRequest.challengeResponse, sa)));
        if(Duration.between(timestamp, Instant.now()).abs().compareTo(Duration.ofMillis(200)) < 1){
            // Sesijski kljuc za alisu i boba
            byte[] k_ab = CryptoService.generateRandomArray(16);
            // Tiket za boba
            ServiceTicketModel serviceTicket = new ServiceTicketModel(identity.getUserName(), k_ab, Instant.now());
            //  Bobov kljuc
            UserService us = UserService.getInstance();
            UserModel bob = us.getUser(ticketRequest.targetUsername);
            if(bob == null) throw new SecurityException("User with username " + ticketRequest.targetUsername + " doesnt exist");
            byte[] kb = bob.getPasswordHash();
            // Posalji odgovor sa tiketom za boba i sesijskim kljucem izmedju boba i alise

            TicketResponseModel responseModel = new TicketResponseModel(
                    CryptoService.encrypt(om.writeValueAsBytes(serviceTicket), kb),
                    CryptoService.encrypt(k_ab, sa)
            );
            responseModel.generateChecksum(sa);
            return responseModel;

        }
        return null;
    }
}
