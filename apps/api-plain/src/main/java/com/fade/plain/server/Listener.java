package com.fade.plain.server;

import java.io.*;
import java.net.*;

public class Listener {

    private final int port;

    public Listener(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Listening on port " + port);
            try (Socket client = serverSocket.accept()) {
                System.out.println("Client connected: " + client.getRemoteSocketAddress());

            }

        }

    }

}
