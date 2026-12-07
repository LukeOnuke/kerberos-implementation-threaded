package com.lukeonuke.kit.handler;

import com.lukeonuke.kit.model.IdentityModel;
import com.lukeonuke.kit.model.UserModel;
import com.lukeonuke.kit.service.ConfigurationService;
import com.lukeonuke.kit.service.CryptoService;
import com.lukeonuke.kit.model.TGTRequestModel;
import com.lukeonuke.kit.model.TGTResponse;
import com.lukeonuke.kit.service.UserService;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;

public class ASRequestHandler implements ServerRequestHandler<TGTRequestModel, TGTResponse> {
    @Override
    public TGTResponse handle(TGTRequestModel tgtRequest) throws Exception {
        UserModel user = UserService.getInstance().getUser(tgtRequest.userName);
        if(user == null) throw new SecurityException();
        ConfigurationService cs = ConfigurationService.getInstance();
        ObjectMapper om = new ObjectMapper();
        byte[] passwordHash = user.getPasswordHash();
        byte[] kkdc_hash = cs.getKKDCPassword();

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

            return new TGTResponse(tgt, sa_Ct);
        }
        throw new SecurityException();
    }
}
