package com.devcity.service;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.HelpRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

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
                "help-1", "lucas_design", "Lucas Vega", "nadia_backend", "Nadia Karim",
                "Spring Boot Shelf Composite",
                "How should we structure multi-shelf pagination when a room has more than 3 projects?",
                null, 25, "KNOCKING", "2026-12-12T09:30:00Z"
        ));
        requests.add(new HelpRequest(
                "help-2", "rohan_cp", "Rohan Das", "maya_ai", "Dr. Maya Lin",
                "PyTorch Triton Kernel Profiling",
                "How do you avoid warp divergence in dynamic sparse MoE routing?",
                "Sort token indices by expert bucket before launching the fused matmul kernel!",
                30, "ANSWERED", "2026-12-11T18:10:00Z"
        ));
    }

    public List<HelpRequest> getAllRequests() {
        return new ArrayList<>(requests);
    }

    public synchronized Map<String, Object> knockOnNeighborDoor(String menteeId, String mentorId, String topic, String question) {
        Developer mentee = developerHomeService.getDeveloper(menteeId);
        Developer mentor = developerHomeService.getDeveloper(mentorId);
        if (mentee == null || mentor == null) return Map.of("success", false, "message", "Neighbor not found.");
        HelpRequest req = new HelpRequest(
                "help-" + System.currentTimeMillis(),
                mentee.getId(), mentee.getDisplayName(),
                mentor.getId(), mentor.getDisplayName(),
                topic, question, null, 25, "KNOCKING", Instant.now().toString()
        );
        requests.add(0, req);
        return Map.of("success", true, "message", "*Knock Knock!* Sent help request to " + mentor.getDisplayName(), "request", req);
    }

    public synchronized Map<String, Object> answerHelpRequest(String requestId, String mentorId, String reply) {
        HelpRequest req = requests.stream().filter(r -> r.getId().equals(requestId)).findFirst().orElse(null);
        Developer mentor = developerHomeService.getDeveloper(mentorId);
        if (req == null || mentor == null) return Map.of("success", false, "message", "Request or mentor not found.");
        req.setMentorReply(reply);
        req.setStatus("ANSWERED");
        mentor.setReputation(mentor.getReputation() + req.getReputationEarned());
        return Map.of("success", true, "message", "Answered! +" + req.getReputationEarned() + " Reputation", "request", req);
    }
}
