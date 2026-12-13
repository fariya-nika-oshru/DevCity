package com.devcity.service;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.ProjectDossier;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Persistence & Collections Registry for DevCity.
 * Demonstrates:
 *  - Collections: Queue (ConcurrentLinkedQueue & PriorityQueue), Set (TreeSet), Comparable & Comparator
 *  - File I/O: FileWriter, FileReader, FileOutputStream, ObjectOutputStream, FileInputStream, ObjectInputStream
 */
@Service
public class ResidentPersistenceService {

    private final Path storageDir;
    private final Path auditLogPath;
    private final Path snapshotDir;

    /** FIFO thread-safe activity queue drained by background worker Thread. */
    private final Queue<String> auditEventQueue = new ConcurrentLinkedQueue<>();

    /** PriorityQueue ordering urgent onboarding/telemetry jobs by priority value. */
    private final Queue<AuditJob> priorityAuditQueue = new PriorityQueue<>(
            Comparator.comparingInt(AuditJob::priority).reversed()
                      .thenComparing(AuditJob::createdAt)
    );

    public record AuditJob(int priority, String createdAt, String description) {}

    public ResidentPersistenceService() {
        this(Paths.get("data"));
    }

    public ResidentPersistenceService(Path baseDir) {
        this.storageDir = baseDir;
        this.auditLogPath = baseDir.resolve("devcity-audit.log");
        this.snapshotDir = baseDir.resolve("snapshots");
        try {
            Files.createDirectories(this.storageDir);
            Files.createDirectories(this.snapshotDir);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to initialize DevCity storage directory", e);
        }
    }

    public void enqueueAuditEvent(String event) {
        String stamped = "[" + Instant.now() + "] " + event;
        auditEventQueue.offer(stamped);
        synchronized (priorityAuditQueue) {
            priorityAuditQueue.offer(new AuditJob(event.contains("REGISTER") ? 10 : 5, Instant.now().toString(), stamped));
        }
    }

    public Queue<String> getAuditEventQueue() {
        return auditEventQueue;
    }

    public synchronized List<AuditJob> drainPriorityQueue(int maxItems) {
        List<AuditJob> drained = new ArrayList<>();
        while (drained.size() < maxItems && !priorityAuditQueue.isEmpty()) {
            drained.add(priorityAuditQueue.poll());
        }
        return drained;
    }

    /** Character stream File I/O: appends audit log lines using FileWriter. */
    public synchronized void writeAuditLogEntry(String line) throws IOException {
        try (FileWriter fw = new FileWriter(auditLogPath.toFile(), true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(line);
            bw.newLine();
        }
    }

    /** Character stream File I/O: reads audit log lines using FileReader. */
    public synchronized List<String> readAuditLogEntries() throws IOException {
        if (!Files.exists(auditLogPath)) {
            return Collections.emptyList();
        }
        List<String> lines = new ArrayList<>();
        try (FileReader fr = new FileReader(auditLogPath.toFile());
             BufferedReader br = new BufferedReader(fr)) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    /** Binary Object Serialization: saves full Developer state via FileOutputStream + ObjectOutputStream. */
    public synchronized Path saveDeveloperBinary(Developer developer) throws IOException {
        Path outFile = snapshotDir.resolve(developer.getId() + ".ser");
        try (FileOutputStream fos = new FileOutputStream(outFile.toFile());
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(developer);
            oos.flush();
        }
        return outFile;
    }

    /** Binary Object Deserialization: restores full Developer object via FileInputStream + ObjectInputStream. */
    public synchronized Developer loadDeveloperBinary(String developerId) throws IOException, ClassNotFoundException {
        Path inFile = snapshotDir.resolve(developerId + ".ser");
        if (!Files.exists(inFile)) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(inFile.toFile());
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (Developer) ois.readObject();
        }
    }

    /** Collections helper: sorted leaderboard using Comparable<Developer> natural ordering. */
    public List<Developer> rankDevelopersNatural(Collection<Developer> devs) {
        List<Developer> sorted = new ArrayList<>(devs);
        Collections.sort(sorted); // Uses Developer.compareTo
        return sorted;
    }

    /** Collections helper: projects ranked by stars & test coverage using Comparator. */
    public List<ProjectDossier> rankProjectsByStarsAndCoverage(Collection<ProjectDossier> projects) {
        List<ProjectDossier> sorted = new ArrayList<>(projects);
        sorted.sort(ProjectDossier.BY_STARS_THEN_COVERAGE);
        return sorted;
    }

    /** Collections helper: deduplicated, alphabetically sorted city-wide skill index via TreeSet. */
    public Set<String> collectAllUniqueSkills(Collection<Developer> devs) {
        Set<String> uniqueSkills = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Developer dev : devs) {
            if (dev.getSkills() != null) {
                uniqueSkills.addAll(dev.getSkills());
            }
            if (dev.getProjects() != null) {
                for (ProjectDossier p : dev.getProjects()) {
                    if (p.getToolsAndTech() != null) {
                        uniqueSkills.addAll(p.getToolsAndTech());
                    }
                }
            }
        }
        return uniqueSkills;
    }
}
