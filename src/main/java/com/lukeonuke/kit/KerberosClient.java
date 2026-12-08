package com.lukeonuke.kit;

import com.lukeonuke.kit.model.*;
import com.lukeonuke.kit.service.ClientStateService;
import com.lukeonuke.kit.service.CryptoService;
import com.lukeonuke.kit.service.TextService;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;

public class KerberosClient {
    public static void main(String[] args) throws NoSuchAlgorithmException {
        final MessageDigest md = MessageDigest.getInstance("MD5");
        final ObjectMapper om = new ObjectMapper();
        final ClientStateService css = ClientStateService.getInstance();

        sendRequest((out, in) -> {
            String username = "alice";
            css.setUsername(username);
            String password = "alice";

            byte[] passwordHash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            TGTRequestModel tgtRequest = new TGTRequestModel(
                    username,
                    CryptoService.encrypt(om.writeValueAsBytes(Instant.now()), passwordHash)
            );
            tgtRequest.generateChecksum(passwordHash);
            out.println(
                    om.writeValueAsString(
                            new RequestModel(
                                    RequestModel.RequestType.AS,
                                    om.writeValueAsString(
                                            tgtRequest
                                    )
                            )
                    )
            );
            System.out.println("TX - TGTRequestModel");
            String tgtResponseRaw = in.readLine();
            System.out.println(tgtResponseRaw);
            final TGTResponseModel response = om.readValue(tgtResponseRaw, TGTResponseModel.class);
            byte[] sa = CryptoService.decrypt(response.sa_ct, passwordHash);
            if(!response.verifyChecksum(sa)) throw new SecurityException("Invalid checksum");

            css.setTgt(response);
            css.setSa(sa);

            System.out.println("TGT: " + TextService.hex(response.tgt));
            System.out.println("Sa: " + TextService.hex(css.getSa()));
        });

        // Drugi korak
        // ===========
        if (css.getTgt() == null) return;
        if (css.getSa() == null) return;

        sendRequest((out, in) -> {
            byte[] sa = css.getSa();
            String target = "bob";

            TicketRequestModel ticketRequest = new TicketRequestModel(
                    CryptoService.encrypt(Instant.now().toString().getBytes(StandardCharsets.UTF_8), sa),
                    target,
                    css.getTgt().tgt
            );
            ticketRequest.generateChecksum(css.getSa());
            out.println(
                    om.writeValueAsString(
                            new RequestModel(
                                    RequestModel.RequestType.TGS,
                                    om.writeValueAsString(ticketRequest)
                            )
                    )
            );
            System.out.println("TX - TicketRequest");

            TicketResponseModel ticketResponse = om.readValue(in.readLine(), TicketResponseModel.class);
            System.out.println("RX - TicketResponse");
            if(!ticketResponse.verifyChecksum(sa)) throw new SecurityException("Invalid checksum");
            css.addTicket(target, ticketResponse);

            System.out.println("Service Ticket: " + TextService.hex(ticketResponse.serviceTicket));
            byte[] k_ab = CryptoService.decrypt(ticketResponse.k_ab, sa);
            System.out.println("Session Key between Alice and Bob: " + TextService.hex(k_ab));
        });
    }

    public static void sendRequest(ThrowingBiConsumer<PrintWriter, BufferedReader> requestSender){
        String host = "127.0.0.1"; // localhost
        int port = 5656;

        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            requestSender.accept(out, in);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

