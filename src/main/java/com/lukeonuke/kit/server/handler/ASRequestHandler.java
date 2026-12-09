package com.lukeonuke.kit.server.handler;

import com.lukeonuke.kit.common.model.IdentityModel;
import com.lukeonuke.kit.server.model.UserModel;
import com.lukeonuke.kit.server.service.ConfigurationService;
import com.lukeonuke.kit.common.service.CryptoService;
import com.lukeonuke.kit.common.model.TGTRequestModel;
import com.lukeonuke.kit.common.model.TGTResponseModel;
import com.lukeonuke.kit.server.service.UserService;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.Instant;

public class ASRequestHandler implements ServerRequestHandler<TGTRequestModel, TGTResponseModel> {
    @Override
    public TGTResponseModel handle(TGTRequestModel tgtRequest) throws Exception {
        UserModel user = UserService.getInstance().getUser(tgtRequest.userName);
        if(user == null) throw new SecurityException("Invalid user!");
        ConfigurationService cs = ConfigurationService.getInstance();
        byte[] passwordHash = user.getPasswordHash();
        byte[] kkdc_hash = cs.getKKDCPassword();

        if(!tgtRequest.verifyChecksum(passwordHash))
            throw new SecurityException("Invalid checksum! Password probably incorrect, or a MIM attack in progress.");

        ObjectMapper om = new ObjectMapper();
        Instant timestamp = om.readValue(CryptoService.decrypt(tgtRequest.encryptedTimestamp, passwordHash), Instant.class);
        if(Duration.between(timestamp, Instant.now()).abs().compareTo(Duration.ofMinutes(1)) < 1) {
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
            System.out.println("ASRequest OK - TX TGTResponse for " + username);
            return response;
        }
        throw new SecurityException();
    }
}
