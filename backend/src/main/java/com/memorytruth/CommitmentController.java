package com.memorytruth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CommitmentController {
    private final JdbcTemplate jdbc;
    public CommitmentController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public record CommitmentRequest(String title, String dueAt) {}

    @PostMapping("/commitments")
    public Map<String, Object> create(@RequestBody CommitmentRequest req) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO commitments(id,title,due_at) VALUES (?,?,?::timestamptz)",
                id, req.title(), req.dueAt());
        return Map.of("id", id.toString(), "title", req.title(), "done", false);
    }

    @GetMapping("/commitments")
    public List<Map<String, Object>> list() {
        return jdbc.queryForList(
            "SELECT id::text, title, due_at::text, done, created_at::text FROM commitments ORDER BY done, due_at NULLS LAST, created_at DESC");
    }

    @PostMapping("/commitments/{id}/done")
    public Map<String, Object> done(@PathVariable String id) {
        jdbc.update("UPDATE commitments SET done=true WHERE id=?::uuid", id);
        return Map.of("id", id, "done", true);
    }

    @GetMapping("/brief")
    public Map<String, Object> brief() {
        var open = jdbc.queryForList(
            "SELECT title, due_at::text FROM commitments WHERE done=false ORDER BY due_at NULLS LAST LIMIT 10");
        var recent = jdbc.queryForList(
            "SELECT content, created_at::text FROM memories ORDER BY created_at DESC LIMIT 5");
        String summary = open.isEmpty()
            ? "Good morning. No open commitments. " + recent.size() + " recent memories saved."
            : "Good morning. You have " + open.size() + " open commitment(s). First: " + open.get(0).get("title");
        return Map.of("summary", summary, "openCommitments", open, "recentMemories", recent);
    }
}
