package com.devcity.controller;

import com.devcity.service.AntiCheatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/anti-cheat")
@CrossOrigin(origins = "*")
public class AntiCheatController {
    private final AntiCheatService antiCheatService;

    public AntiCheatController(AntiCheatService antiCheatService) {
        this.antiCheatService = antiCheatService;
    }

    @GetMapping("/simulate")
    public ResponseEntity<Map<String, Object>> simulateAudit() {
        return ResponseEntity.ok(antiCheatService.runAuditSimulation());
    }
}
