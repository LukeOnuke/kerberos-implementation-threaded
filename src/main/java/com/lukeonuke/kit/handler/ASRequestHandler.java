package com.lukeonuke.kit.handler;

import com.lukeonuke.kit.model.IdentityModel;
import com.lukeonuke.kit.model.UserModel;
import com.lukeonuke.kit.service.ConfigurationService;
import com.lukeonuke.kit.service.CryptoService;
import com.lukeonuke.kit.model.TGTRequestModel;
import com.lukeonuke.kit.model.TGTResponseModel;
import com.lukeonuke.kit.service.UserService;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.Instant;

public class ASRequestHandler implements ServerRequestHandler<TGTRequestModel, TGTResponseModel> {
    @Override
    public TGTResponseModel handle(TGTRequestModel tgtRequest) throws Exception {
        UserModel user = UserService.getInstance().getUser(tgtRequest.userName);
        if(user == null) throw new SecurityException("Invalid user");
        ConfigurationService cs = ConfigurationService.getInstance();
        byte[] passwordHash = user.getPasswordHash();
        byte[] kkdc_hash = cs.getKKDCPassword();

        if(!tgtRequest.verifyChecksum(passwordHash)) throw new SecurityException("Invalid checksum");

        ObjectMapper om = new ObjectMapper();
        Instant timestamp = om.readValue(CryptoService.decrypt(tgtRequest.encryptedTimestamp, passwordHash), Instant.class);
        if(Duration.between(timestamp, Instant.now()).abs().compareTo(Duration.ofMillis(200)) < 1) {
            System.out.println("REQ AUTH OK");

            // Generisanje Ticket Granting Ticket
            // Sa - Sesijski kljuc Alise
            byte[] sa = CryptoService.generateRandomArray(16);
            // sa_Ct - Sifrovan sesiski kljuc sa, spreman za prenos preko mreze.
            byte[] sa_Ct = CryptoService.encrypt(sa, passwordHash);
            final String username = user.getUsername();
            byte[] sa_user = om.writeValueAsBytes(new IdentityModel(username, Instant.now(), Instant.now().plus(Duration.ofDays(1)), sa));
            byte[] tgt = CryptoService.encrypt(sa_user, kkdc_hash);

            TGTResponseModel response = new TGTResponseModel(tgt, sa_Ct);
            response.generateChecksum(sa);
            return response;
        }
        throw new SecurityException();
    }
}
