package com.lukeonuke.kit;

import com.lukeonuke.kit.handler.ASRequestHandler;
import com.lukeonuke.kit.handler.TGSRequestHandler;
import com.lukeonuke.kit.model.RequestModel;
import com.lukeonuke.kit.model.TGTRequestModel;
import com.lukeonuke.kit.model.TicketRequestModel;
import com.lukeonuke.kit.service.ConfigurationService;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.SecureRandom;

public class KerberosServer {
    public static void main(String[] args) {
        int port = 5656;
        final ObjectMapper om = new ObjectMapper();
        final SecureRandom secureRandom = new SecureRandom();
        final String KKDC_PASSWORD = "KKDC";
        String user = "alice";
        String password = "TopSecret";
        ConfigurationService.getInstance();


        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on port " + port + "...");

            while (true) {
                // Wait for a client connection
                Socket clientSocket = serverSocket.accept();
                System.out.println("Established connection");

                Thread handler = new Thread(() -> {
                    try (
                            Socket socket = clientSocket;
                            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                            ) {
                        System.out.println("1");
                        String requestString = in.readLine();
                        System.out.println("Request string " + requestString);
                        RequestModel request = om.readValue(requestString, RequestModel.class);
                        System.out.println("Incomming " + request.getRequestType() + " request from: " + clientSocket.getInetAddress());

                        switch (request.getRequestType()) {
                            case AS -> {
                                TGTRequestModel tgtRequest = om.readValue(request.getRequestBody(), TGTRequestModel.class);
                                out.println(om.writeValueAsString( new ASRequestHandler().handle(tgtRequest) ));
                            }
                            case TGS -> {
                                TicketRequestModel ticketRequest = om.readValue(request.getRequestBody(), TicketRequestModel.class);
                                out.println(om.writeValueAsString( new TGSRequestHandler().handle(ticketRequest) ));
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Socket error: " + e);
                        e.printStackTrace();
                    }
                });
                handler.start();

            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    private static void startThread(Runnable runnable) {
        new Thread(runnable).start();
    }
}
