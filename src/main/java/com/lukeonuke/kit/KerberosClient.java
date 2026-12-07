package com.lukeonuke.kit;

import com.lukeonuke.kit.model.*;
import com.lukeonuke.kit.service.CryptoService;
import com.lukeonuke.kit.service.TextService;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Arrays;

public class KerberosClient {
    public static void main(String[] args) throws NoSuchAlgorithmException {
        String host = "127.0.0.1"; // localhost
        int port = 5656;

        String username = "alice";
        String password = "alice";
        final MessageDigest md = MessageDigest.getInstance("MD5");
        final ObjectMapper mapper = new ObjectMapper();
        TGTResponse tgtResponse = null;
        byte[] sa = null;

        // Prvi korak
        // ==========
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {


            byte[] passwordHash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            System.out.println(mapper.writeValueAsString(
                    new RequestModel(
                            RequestModel.RequestType.AS,
                            mapper.writeValueAsString(new TGTRequestModel(username, passwordHash))
                    )
            ));
            out.println(
                    mapper.writeValueAsString(
                            new RequestModel(
                                    RequestModel.RequestType.AS,
                                    mapper.writeValueAsString(new TGTRequestModel(username, passwordHash))
                            )
                    )
            );
            System.out.println("TX - TGTRequestModel");
            String tgtResponseRaw = in.readLine();
            System.out.println(tgtResponseRaw);
            tgtResponse = mapper.readValue(tgtResponseRaw, TGTResponse.class);
            System.out.println("TGT: " + TextService.hex(tgtResponse.tgt));
            sa = CryptoService.decrypt(tgtResponse.sa_ct, passwordHash);
            System.out.println("Sa: " + TextService.hex(sa));
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }

        // Drugi korak
        // ===========
        if (tgtResponse == null) return;
        if (sa == null) return;
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out.println(
                    mapper.writeValueAsString(
                            new RequestModel(
                                    RequestModel.RequestType.TGS,
                                    mapper.writeValueAsString(new TicketRequestModel(
                                            CryptoService.encrypt(Instant.now().toString().getBytes(StandardCharsets.UTF_8), sa),
                                            username,
                                            "bob",
                                            tgtResponse.tgt
                                    ))
                            )
                    )
            );

            ;
            System.out.println("TX - TicketRequest");

            TicketResponseModel ticketResponse = mapper.readValue(in.readLine(), TicketResponseModel.class);
            System.out.println("RX - TicketResponse");
            System.out.println("Service Ticket: " + TextService.hex(ticketResponse.serviceTicket));
            byte[] k_ab = CryptoService.decrypt(ticketResponse.k_ab, sa);
            System.out.println("Session Key between Alice and Bob: " + TextService.hex(k_ab));System.out.println(sa.length);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }
}

