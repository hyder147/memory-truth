package com.memorytruth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class MemoryController {
    private final JdbcTemplate jdbc;
    public MemoryController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public record SaveRequest(String type, String content, String source) {}
    public record AskRequest(String question) {}

    @PostMapping("/memories")
    public Map<String, Object> save(@RequestBody SaveRequest req) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO memories(id,type,content,source) VALUES (?,?,?,?)",
                id, req.type() == null ? "text" : req.type(), req.content(),
                req.source() == null ? "manual" : req.source());
        return Map.of("id", id.toString(), "saved", true, "content", req.content());
    }

    @GetMapping("/memories")
    public List<Map<String, Object>> list() {
        return jdbc.queryForList(
            "SELECT id::text, type, content, source, created_at::text FROM memories ORDER BY created_at DESC LIMIT 50");
    }

    @PostMapping("/ask")
    public Map<String, Object> ask(@RequestBody AskRequest req) {
        String q = req.question() == null ? "" : req.question().toLowerCase();
        List<String> words = Arrays.stream(q.split("\\W+"))
                .filter(w -> w.length() > 3).toList();
        List<Map<String, Object>> hits = new ArrayList<>();
        for (String w : words) {
            hits.addAll(jdbc.queryForList(
                "SELECT id::text, content, source, created_at::text FROM memories WHERE lower(content) LIKE ? ORDER BY created_at DESC LIMIT 5",
                "%" + w + "%"));
            if (!hits.isEmpty()) break;
        }
        if (hits.isEmpty()) {
            return Map.of("answer", "Not in your memory. I will not invent it.",
                          "confidence", "none", "sources", List.of());
        }
        Map<String, Object> top = hits.get(0);
        return Map.of(
            "answer", "From your memory: " + top.get("content"),
            "confidence", "high",
            "sources", hits);
    }
}
