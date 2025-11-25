package com.aqi.controller;

import com.aqi.service.AqiService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AqiController {

    private final AqiService service;

    public AqiController(AqiService service) {
        this.service = service;
    }

    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam(required = false) String city) {
        try {
            if (city == null || city.isBlank()) {
                return ResponseEntity.ok(Map.of("status", "ok", "seeds", service.seeds()));
            }
            JsonNode n = service.search(city.trim());
            return ResponseEntity.ok(n);
        } catch (Exception e) {
            return ResponseEntity.status(502).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/city/{city}")
    public ResponseEntity<?> city(@PathVariable String city) {
        try {
            JsonNode n = service.city(city.trim());
            return ResponseEntity.ok(n);
        } catch (Exception e) {
            return ResponseEntity.status(502).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
