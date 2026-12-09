package com.lukeonuke.kit.common.service;

import com.lukeonuke.kit.ThrowingBiConsumer;
import com.lukeonuke.kit.common.model.*;
import tools.jackson.databind.ObjectMapper;

import javax.security.auth.login.LoginException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;

/**
 * Klasa koja sadrzi sve potrebne metode za komunikaciju sa Kerberos serverom.
 */
public class KerberosClientService {
    /**
     * Bavi se bezbednim otvaranjem i zatvaranjem socketa i povezanih strimova. Povezuje se na predefinisanu adresu i port.
     * ThrowingBiConsumer<PrintWriter, BufferedReader>.
     * @param requestSender ThrowingBiConsumer<PrintWriter, BufferedReader> interfejs preko koga se prikazuju tokovi
     *                      soketa i unutar koga se pise programska logika zahteva.
     */
    public static void sendRequest(String host, int port, ThrowingBiConsumer<PrintWriter, BufferedReader> requestSender){
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            requestSender.accept(out, in);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Bavi se bezbednim otvaranjem i zatvaranjem socketa i povezanih strimova. Povezuje se na predefinisanu adresu i port.
     * ThrowingBiConsumer<PrintWriter, BufferedReader>.
     * @param requestSender ThrowingBiConsumer<PrintWriter, BufferedReader> interfejs preko koga se prikazuju tokovi
     *                      soketa i unutar koga se pise programska logika zahteva.
     */
    public static void sendRequest(ThrowingBiConsumer<PrintWriter, BufferedReader> requestSender){
        String host = "127.0.0.1"; // localhost
        int port = 5656;

        sendRequest(host, port, requestSender);
    }

    /**
     * Kompletna implementacija prve faze kerberos protokola, salje {@link TGTRequestModel}, poznat u dokumentaciji kao
     * AS_REQ (Authentification Service Request). Dobijene podatke preradjuje i stavlja u singleton utility klasu
     * {@link ClientStateService}.
     * @param username Username korisnika koji salje TGTRequest (AS_REQ)
     * @param password Password korisnika koji salje TGTRequest (AS_REQ)
     * @throws  NoSuchAlgorithmException U skoro pa nemogucoj mogucnosti da korisceni hashing algoritam ne postoji u
     *          jvm-u.
     */
    public static void authentificationService(String username, String password){
        final ObjectMapper om = new ObjectMapper();
        final ClientStateService css = ClientStateService.getInstance();

        sendRequest((out, in) -> {
            css.setUsername(username);

            byte[] passwordHash = CryptoService.hashPassword(password);
            css.setKa(passwordHash);
            TGTRequestModel tgtRequest = new TGTRequestModel(
                    username,
                    CryptoService.encrypt(om.writeValueAsBytes(Instant.now()), passwordHash)
            );
            tgtRequest.generateChecksum(passwordHash);
            out.println(
                    om.writeValueAsString(
                            new RequestModel(
                                    RequestModel.RequestType.KERBEROS_AS,
                                    om.writeValueAsString(
                                            tgtRequest
                                    )
                            )
                    )
            );
            System.out.println("TX - TGTRequestModel");
            String tgtResponseRaw = in.readLine();
            if(tgtResponseRaw == null) throw new LoginException("Authentification with KDS failed!");
            System.out.println(tgtResponseRaw);
            final TGTResponseModel response = om.readValue(tgtResponseRaw, TGTResponseModel.class);
            byte[] sa = CryptoService.decrypt(response.sa_ct, passwordHash);
            if(!response.verifyChecksum(sa)) throw new SecurityException("Invalid checksum!");

            css.setTgt(response);
            css.setSa(sa);

            System.out.println(" ==> Result of authentificationService <== ");
            System.out.println("TGT: " + TextService.hex(response.tgt));
            System.out.println("Sa: " + TextService.hex(css.getSa()));
        });
    }

    /**
     * Bavi se drugom fazom kerberos protokola, nabavljanjem ticket-a za komunikaciju sa subjektima. Salje
     * {@link TicketRequestModel}, u dokumentaciji cesto poznat kao TGS_REQ. Uzima informacije o trenutnom korisniku iz
     * singleton utility klase {@link ClientStateService}.
     * @param target Korisnicko ime subjekta za koji nam treba ticket.
     * koristi.
     */
    public static void ticketGrantingService(String target){
        final ObjectMapper om = new ObjectMapper();
        final ClientStateService css = ClientStateService.getInstance();

        if (css.getTgt() == null) throw new IllegalStateException("TGT (Ticket Granting Ticket) is null in ClientStateService. Did you call AS?");
        if (css.getSa() == null) throw new IllegalStateException("Sa (Service key for, Alice, current user) is null in ClientStateService. Did you call AS?");;

        sendRequest((out, in) -> {
            byte[] sa = css.getSa();

            TicketRequestModel ticketRequest = new TicketRequestModel(
                    CryptoService.encrypt(Instant.now().toString().getBytes(StandardCharsets.UTF_8), sa),
                    target,
                    css.getTgt().tgt
            );
            ticketRequest.generateChecksum(css.getSa());
            out.println(
                    om.writeValueAsString(
                            new RequestModel(
                                    RequestModel.RequestType.KERBEROS_TGS,
                                    om.writeValueAsString(ticketRequest)
                            )
                    )
            );
            System.out.println("TX - TicketRequest");

            TicketResponseModel ticketResponse = om.readValue(in.readLine(), TicketResponseModel.class);
            System.out.println("RX - TicketResponse");
            if(!ticketResponse.verifyChecksum(sa)) throw new SecurityException("Invalid checksum!");
            ticketResponse.k_ab = CryptoService.decrypt(ticketResponse.k_ab, sa);
            css.addTicket(target, ticketResponse);

            System.out.println(" ==> Result of ticketGrantingService(" + target + ") <== ");
            System.out.println("Service Ticket: " + TextService.hex(ticketResponse.serviceTicket));
            byte[] k_ab = ticketResponse.k_ab;
            System.out.println("Session Key between " + css.getUsername() + " and " + target + ": " + TextService.hex(k_ab));
        });
    }
}
