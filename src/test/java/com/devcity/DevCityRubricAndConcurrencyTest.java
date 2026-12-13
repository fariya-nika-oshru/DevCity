package com.devcity;

import com.devcity.domain.builder.ProjectDossierBuilder;
import com.devcity.domain.model.*;
import com.devcity.net.CitySyncSocketClient;
import com.devcity.net.CitySyncSocketServer;
import com.devcity.service.DeveloperHomeService;
import com.devcity.service.ResidentPersistenceService;
import com.devcity.service.WorldStateService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies Java Collections (Queue, Set, Comparator, Comparable),
 * File I/O (FileReader, FileWriter, FileInputStream, FileOutputStream, ObjectInputStream, ObjectOutputStream),
 * Multithreading (Thread, concurrency), and TCP Socket Programming (ServerSocket + Socket Client).
 */
public class DevCityRubricAndConcurrencyTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Collections: Queue, PriorityQueue, TreeSet, Comparable<Developer>, and Comparator")
    void testCollectionsQueueSetComparableComparator() {
        DeveloperHomeService homeService = new DeveloperHomeService();
        ResidentPersistenceService persistence = new ResidentPersistenceService(tempDir);

        // 1. Comparable<Developer> natural ordering (descending composite score)
        List<Developer> sortedNatural = persistence.rankDevelopersNatural(homeService.getAllDevelopers());
        assertTrue(sortedNatural.size() >= 6);
        for (int i = 0; i < sortedNatural.size() - 1; i++) {
            double s1 = sortedNatural.get(i).getScoreBreakdown().getCompositeScore();
            double s2 = sortedNatural.get(i + 1).getScoreBreakdown().getCompositeScore();
            assertTrue(s1 >= s2, "Comparable<Developer> must order descending by compositeScore");
        }

        // 2. Comparator<ProjectDossier> by stars then coverage
        ProjectDossier low = new ProjectDossierBuilder().id("p-low").title("Alpha").metrics(5, 1, 70).build();
        ProjectDossier high = new ProjectDossierBuilder().id("p-high").title("Beta").metrics(95, 10, 92).build();
        List<ProjectDossier> sortedProj = persistence.rankProjectsByStarsAndCoverage(Arrays.asList(low, high));
        assertEquals("p-high", sortedProj.get(0).getId());

        // 3. TreeSet deduplicated sorted skill set
        Set<String> skills = persistence.collectAllUniqueSkills(homeService.getAllDevelopers());
        assertTrue(skills.contains("PyTorch"));
        assertTrue(skills.contains("Spring Boot"));

        // 4. Queue & PriorityQueue ordering
        persistence.enqueueAuditEvent("EDIT project-1");
        persistence.enqueueAuditEvent("REGISTER new-user");
        assertEquals(2, persistence.getAuditEventQueue().size());
        assertTrue(persistence.getAuditEventQueue().poll().contains("EDIT"));

        List<ResidentPersistenceService.AuditJob> jobs = persistence.drainPriorityQueue(2);
        assertEquals(2, jobs.size());
        assertEquals(10, jobs.get(0).priority(), "REGISTER job must be polled first from PriorityQueue");
    }

    @Test
    @DisplayName("File I/O: FileWriter/FileReader text logs & ObjectOutputStream/ObjectInputStream binary serialization")
    void testFileIoStreamsAndObjectSerialization() throws Exception {
        DeveloperHomeService homeService = new DeveloperHomeService();
        ResidentPersistenceService persistence = new ResidentPersistenceService(tempDir);

        // Character Streams: FileWriter & FileReader
        persistence.writeAuditLogEntry("AUDIT_LINE_1|fariya_oshru");
        persistence.writeAuditLogEntry("AUDIT_LINE_2|maya_ai");
        List<String> lines = persistence.readAuditLogEntries();
        assertEquals(2, lines.size());
        assertEquals("AUDIT_LINE_1|fariya_oshru", lines.get(0));

        // Byte Streams + Object Serialization: FileOutputStream/ObjectOutputStream -> FileInputStream/ObjectInputStream
        Developer original = homeService.getDeveloper("fariya_oshru");
        assertNotNull(original);
        Path binaryFile = persistence.saveDeveloperBinary(original);
        assertTrue(binaryFile.toFile().exists());

        Developer deserialized = persistence.loadDeveloperBinary("fariya_oshru");
        assertNotNull(deserialized);
        assertEquals(original.getDisplayName(), deserialized.getDisplayName());
        assertEquals(original.getProjects().size(), deserialized.getProjects().size());
        assertEquals(original.getDistrict(), deserialized.getDistrict());
    }

    @Test
    @DisplayName("Threads & Networking: Multi-Threaded ServerSocket + concurrent TCP Socket Clients")
    void testMultiThreadedTcpSocketServerAndClients() throws Exception {
        DeveloperHomeService homeService = new DeveloperHomeService();
        WorldStateService worldService = new WorldStateService(homeService);
        ResidentPersistenceService persistence = new ResidentPersistenceService(tempDir);

        CitySyncSocketServer server = new CitySyncSocketServer(homeService, worldService, persistence, 0);
        server.start();
        try {
            assertTrue(server.isRunning());
            int port = server.getBoundPort();
            assertTrue(port > 0);

            // Spawn 4 concurrent client Threads hitting the TCP ServerSocket simultaneously
            int threadCount = 4;
            CountDownLatch startGate = new CountDownLatch(1);
            List<Future<String>> futures = new ArrayList<>();
            ExecutorService pool = Executors.newFixedThreadPool(threadCount);

            for (int i = 0; i < threadCount; i++) {
                final int idx = i;
                futures.add(pool.submit(() -> {
                    startGate.await();
                    if (idx == 0) return CitySyncSocketClient.sendCommand("localhost", port, "PING");
                    if (idx == 1) return CitySyncSocketClient.sendCommand("localhost", port, "STATS");
                    if (idx == 2) return CitySyncSocketClient.sendCommand("localhost", port, "RESIDENT fariya_oshru");
                    return CitySyncSocketClient.sendCommand("localhost", port, "MSG FacultyTester|Socket connection verified!");
                }));
            }
            startGate.countDown();

            List<String> replies = new ArrayList<>();
            for (Future<String> f : futures) {
                replies.add(f.get(5, TimeUnit.SECONDS));
            }
            pool.shutdownNow();

            assertTrue(replies.get(0).startsWith("PONG DevCity TCP Server"));
            assertTrue(replies.get(1).contains("districts=13"));
            assertTrue(replies.get(2).contains("Fariya Nika Oshru") && replies.get(2).contains("rooms=7"));
            assertTrue(replies.get(3).startsWith("ACK delivered message"));
            assertTrue(server.getRequestsHandled() >= 4);

            // Allow background DevCity-Audit-Worker thread to flush the queued MSG audit line to FileWriter
            Thread.sleep(500);
            List<String> logs = persistence.readAuditLogEntries();
            assertFalse(logs.isEmpty(), "Background worker thread must flush queued events to FileWriter log");
        } finally {
            server.stop();
        }
    }
}
