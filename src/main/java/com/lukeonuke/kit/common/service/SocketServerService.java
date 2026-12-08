package com.lukeonuke.kit.common.service;

import com.lukeonuke.kit.server.service.ConfigurationService;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.BiConsumer;

public class SocketServerService {
    public static void startServer(int port, BiConsumer<BufferedReader, PrintWriter> requestHandler) {
        final ObjectMapper om = new ObjectMapper();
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
                        requestHandler.accept(in, out);
                    } catch (IOException e) {
                        System.err.println("Socket error: " + e + " " + e.getMessage());
                        e.printStackTrace();
                    } catch (JacksonException ignored){

                    }
                });
                handler.start();

            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
