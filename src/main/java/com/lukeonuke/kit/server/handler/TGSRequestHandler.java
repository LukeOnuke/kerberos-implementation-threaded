package com.lukeonuke.kit.server.handler;

import com.lukeonuke.kit.common.model.IdentityModel;
import com.lukeonuke.kit.common.model.ServiceTicketModel;
import com.lukeonuke.kit.common.model.TicketRequestModel;
import com.lukeonuke.kit.common.model.TicketResponseModel;
import com.lukeonuke.kit.server.model.UserModel;
import com.lukeonuke.kit.server.service.ConfigurationService;
import com.lukeonuke.kit.common.service.CryptoService;
import com.lukeonuke.kit.server.service.UserService;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.Instant;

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
            ServiceTicketModel serviceTicket = new ServiceTicketModel(identity.getUserName(), k_ab, Instant.now(), Instant.now().plus(Duration.ofDays(1)));
            //  Bobov kljuc
            UserService us = UserService.getInstance();
            UserModel bob = us.getUser(ticketRequest.targetUsername);
            if(bob == null) throw new SecurityException("User with username " + ticketRequest.targetUsername + " doesnt exist");
            byte[] kb = bob.getPasswordHash();
            // Potpisi i TamperProof-uj serviceTicket odvojeno, da bi bob jednog dana mogao da proveri dal je pipan.
            serviceTicket.generateChecksum(kb);

            // Posalji odgovor sa tiketom za boba i sesijskim kljucem izmedju boba i alise
            TicketResponseModel responseModel = new TicketResponseModel(
                    CryptoService.encrypt(om.writeValueAsBytes(serviceTicket), kb),
                    CryptoService.encrypt(k_ab, sa)
            );
            responseModel.generateChecksum(sa); // Generisi potpisani checksum
            System.out.println("TGSRequest OK - TX TicketResponseModel for " + identity.getUserName());
            return responseModel;

        }
        return null;
    }
}
