package com.devcity.net;

import com.devcity.domain.model.CityDistrict;
import com.devcity.domain.model.Developer;
import com.devcity.service.DeveloperHomeService;
import com.devcity.service.ResidentPersistenceService;
import com.devcity.service.WorldStateService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Multi-Threaded TCP Socket Server for DevCity real-time telemetry, resident queries,
 * and asynchronous File I/O queue persistence.
 * Demonstrates:
 *  - ServerSocket & Socket networking
 *  - Dedicated acceptor Thread, per-client worker Threads, and background audit queue worker Thread
 */
@Service
public class CitySyncSocketServer implements Runnable {

    private final DeveloperHomeService developerHomeService;
    private final WorldStateService worldStateService;
    private final ResidentPersistenceService persistenceService;
    private final int configuredPort;

    private ServerSocket serverSocket;
    private Thread acceptorThread;
    private Thread auditWorkerThread;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicInteger clientCounter = new AtomicInteger(0);
    private final AtomicInteger requestsHandled = new AtomicInteger(0);

    public CitySyncSocketServer(
            DeveloperHomeService developerHomeService,
            WorldStateService worldStateService,
            ResidentPersistenceService persistenceService,
            @Value("${devcity.socket.port:9095}") int configuredPort) {
        this.developerHomeService = developerHomeService;
        this.worldStateService = worldStateService;
        this.persistenceService = persistenceService;
        this.configuredPort = configuredPort;
    }

    @PostConstruct
    public synchronized void start() {
        if (running.get()) return;
        try {
            try {
                this.serverSocket = new ServerSocket(configuredPort);
            } catch (IOException busy) {
                // Fallback to ephemeral port if configuredPort is already bound
                this.serverSocket = new ServerSocket(0);
            }
            running.set(true);

            this.acceptorThread = new Thread(this, "DevCity-Socket-Acceptor");
            this.acceptorThread.setDaemon(true);
            this.acceptorThread.start();

            this.auditWorkerThread = new Thread(this::runAuditQueueLoop, "DevCity-Audit-Worker");
            this.auditWorkerThread.setDaemon(true);
            this.auditWorkerThread.start();

            persistenceService.enqueueAuditEvent("SYSTEM_SOCKET_START port=" + serverSocket.getLocalPort());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to start CitySyncSocketServer", e);
        }
    }

    @Override
    public void run() {
        while (running.get() && serverSocket != null && !serverSocket.isClosed()) {
            try {
                Socket clientSocket = serverSocket.accept();
                int id = clientCounter.incrementAndGet();
                Thread worker = new Thread(new ClientHandler(clientSocket), "DevCity-Socket-Client-" + id);
                worker.setDaemon(true);
                worker.start();
            } catch (SocketException closed) {
                break;
            } catch (IOException ignored) {
            }
        }
    }

    private void runAuditQueueLoop() {
        while (running.get()) {
            try {
                String event = persistenceService.getAuditEventQueue().poll();
                while (event != null) {
                    persistenceService.writeAuditLogEntry(event);
                    event = persistenceService.getAuditEventQueue().poll();
                }
                Thread.sleep(300);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            } catch (IOException ignored) {
            }
        }
    }

    @PreDestroy
    public synchronized void stop() {
        running.set(false);
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
        }
        if (auditWorkerThread != null) {
            auditWorkerThread.interrupt();
        }
    }

    public int getBoundPort() {
        return serverSocket != null ? serverSocket.getLocalPort() : -1;
    }

    public boolean isRunning() {
        return running.get() && serverSocket != null && !serverSocket.isClosed();
    }

    public int getRequestsHandled() {
        return requestsHandled.get();
    }

    public int getConnectedClientsSpawned() {
        return clientCounter.get();
    }

    private class ClientHandler implements Runnable {
        private final Socket socket;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (Socket s = socket;
                 BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                 PrintWriter out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(s.getOutputStream())), true)) {

                String line;
                while ((line = in.readLine()) != null) {
                    String cmd = line.trim();
                    if (cmd.isEmpty()) continue;
                    requestsHandled.incrementAndGet();

                    if ("QUIT".equalsIgnoreCase(cmd)) {
                        out.println("BYE");
                        break;
                    }
                    String response = handleCommand(cmd);
                    out.println(response);
                }
            } catch (IOException ignored) {
            }
        }
    }

    public String handleCommand(String cmd) {
        String upper = cmd.toUpperCase();
        if ("PING".equals(upper)) {
            return "PONG DevCity TCP Server active on port " + getBoundPort()
                    + " (thread=" + Thread.currentThread().getName() + ")";
        }
        if ("STATS".equals(upper)) {
            return String.format("STATS districts=%d residents=%d queuedEvents=%d requests=%d",
                    CityDistrict.values().length,
                    developerHomeService.getAllDevelopers().size(),
                    persistenceService.getAuditEventQueue().size(),
                    requestsHandled.get());
        }
        if ("LEADERBOARD".equals(upper)) {
            List<Developer> top = persistenceService.rankDevelopersNatural(developerHomeService.getAllDevelopers());
            String summary = top.stream().limit(3)
                    .map(d -> d.getDisplayName() + "(" + (d.getScoreBreakdown() != null ? Math.round(d.getScoreBreakdown().getCompositeScore()) : 0) + ")")
                    .collect(Collectors.joining(", "));
            return "LEADERBOARD " + summary;
        }
        if (upper.startsWith("RESIDENT ")) {
            String target = cmd.substring(9).trim();
            Developer dev = developerHomeService.getDeveloper(target);
            if (dev == null) return "NOT_FOUND " + target;
            int rooms = developerHomeService.getHome(dev.getId()).getRooms().size();
            return String.format("RESIDENT name=%s district=%s rooms=%d projects=%d",
                    dev.getDisplayName(), dev.getDistrict().getDisplayName(), rooms, dev.getProjects().size());
        }
        if (upper.startsWith("MSG ")) {
            String payload = cmd.substring(4).trim();
            String[] parts = payload.split("\\|", 2);
            String author = parts.length > 0 && !parts[0].isBlank() ? parts[0].trim() : "SocketClient";
            String msg = parts.length > 1 ? parts[1].trim() : payload;
            worldStateService.addMessage(author, msg);
            persistenceService.enqueueAuditEvent("SOCKET_MSG from=" + author + " text=" + msg);
            return "ACK delivered message from " + author;
        }
        return "ERR unknown command: " + cmd;
    }
}
