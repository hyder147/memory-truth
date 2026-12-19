package com.memorytruth;

import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;
import java.util.*;
import com.fasterxml.jackson.databind.*;

@Service
public class EmbeddingService {
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public String embed(String text) {
        try {
            String body = mapper.writeValueAsString(Map.of(
                "model", "nomic-embed-text", "prompt", text));
            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:11434/api/embeddings"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            String resp = http.send(req, HttpResponse.BodyHandlers.ofString()).body();
            JsonNode arr = mapper.readTree(resp).get("embedding");
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < arr.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(arr.get(i).asDouble());
            }
            return sb.append("]").toString();
        } catch (Exception e) {
            return null;
        }
    }
}
