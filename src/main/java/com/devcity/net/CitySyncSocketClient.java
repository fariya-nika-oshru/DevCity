package com.devcity.net;

import java.io.*;
import java.net.Socket;

/**
 * TCP Socket Client that communicates with CitySyncSocketServer.
 * Can be called programmatically by REST diagnostics, JUnit concurrency tests,
 * or executed standalone from the command line.
 */
public class CitySyncSocketClient {

    public static String sendCommand(String host, int port, String command) throws IOException {
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            socket.setSoTimeout(4000);
            out.println(command);
            String response = in.readLine();
            out.println("QUIT");
            return response;
        }
    }

    public static void main(String[] args) throws Exception {
        String host = "localhost";
        int port = 9095;
        String command = args.length > 0 ? String.join(" ", args) : "STATS";
        String reply = sendCommand(host, port, command);
        System.out.println("[CitySyncSocketClient] -> " + command);
        System.out.println("[CitySyncSocketServer] <- " + reply);
    }
}
