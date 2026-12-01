package com.devcity.service;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.HelpRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Mentor / Help System:
 * Developers stuck on a problem can "knock" on a higher-tier neighbor's door.
 * Helping earns Reputation — which is more meaningful than coins!
 */
@Service
public class MentorService {
    private final DeveloperHomeService developerHomeService;
    private final List<HelpRequest> requests = new CopyOnWriteArrayList<>();

    public MentorService(DeveloperHomeService developerHomeService) {
        this.developerHomeService = developerHomeService;
        seedRequests();
    }

    private void seedRequests() {
        requests.add(new HelpRequest(
                "help-1", "bob_devops", "Bob Stone", "player", "Alex Rivera (You)",
                "Chain of Responsibility Ordering",
                "Should DailyCreditCapFilter run before or after GeneratedCodeFilter in our anti-cheat chain?",
                null, 25, "KNOCKING", "2026-12-01T09:30:00Z"
        ));
        requests.add(new HelpRequest(
                "help-2", "player", "Alex Rivera (You)", "alice_ai", "Alice Vance",
                "PyTorch ONNX Quantization",
                "How do you preserve attention precision when quantizing UNet blocks to INT8?",
                "Use calibration datasets with per-channel activation scaling on Q/K/V projections!",
                30, "ANSWERED", "2026-11-30T18:10:00Z"
        ));
    }

    public List<HelpRequest> getAllRequests() {
        return new ArrayList<>(requests);
    }

    public synchronized Map<String, Object> knockOnNeighborDoor(String menteeId, String mentorId, String topic, String question) {
        Developer mentee = developerHomeService.getDeveloper(menteeId);
        Developer mentor = developerHomeService.getDeveloper(mentorId);
        if (mentee == null || mentor == null) {
            return Map.of("success", false, "message", "Neighbor not found.");
        }
        HelpRequest req = new HelpRequest(
                "help-" + System.currentTimeMillis(),
                mentee.getId(), mentee.getDisplayName(),
                mentor.getId(), mentor.getDisplayName(),
                topic, question, null, 25, "KNOCKING", Instant.now().toString()
        );
        requests.add(0, req);
        return Map.of(
                "success", true,
                "message", "*Knock Knock!* Sent help request to " + mentor.getDisplayName() + " (" + mentor.getDistrict().getDisplayName() + ").",
                "request", req
        );
    }

    public synchronized Map<String, Object> answerHelpRequest(String requestId, String mentorId, String reply) {
        HelpRequest req = requests.stream().filter(r -> r.getId().equals(requestId)).findFirst().orElse(null);
        Developer mentor = developerHomeService.getDeveloper(mentorId);
        if (req == null || mentor == null) {
            return Map.of("success", false, "message", "Help request or mentor not found.");
        }
        if ("ANSWERED".equals(req.getStatus())) {
            return Map.of("success", false, "message", "Already answered.");
        }
        req.setMentorReply(reply);
        req.setStatus("ANSWERED");
        mentor.setReputation(mentor.getReputation() + req.getReputationEarned());

        return Map.of(
                "success", true,
                "message", "Helped " + req.getMenteeName() + "! Earned +" + req.getReputationEarned() + " Mentor Reputation.",
                "reputation", mentor.getReputation(),
                "request", req
        );
    }
}
