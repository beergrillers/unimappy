package change.it.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;
import java.util.Iterator;

/**
 * Service for adding or updating connections in the map.json file.
 */
public class ConnectionService {
    /** Path to the map JSON file. */
    private static final String JSON_PATH = "src/main/resources/map.json";
    /** Jackson ObjectMapper for JSON operations. */
    private ObjectMapper mapper = new ObjectMapper();
    /** Path object for the map file. */
    private Path filePath;

    public ConnectionService() throws Exception {
        Path p = Paths.get(JSON_PATH);
        if (!Files.exists(p)) {
            p = Paths.get("map.json");
        }
        this.filePath = p;
    }

    /**
     * Adds or updates a connection based on the parameters.
     */
    /**
     * Adds or updates a connection. Returns true if updated, false if added.
     */
    public boolean addOrUpdateConnection(
            String type, String name,
            String start, String end,
            double distance, int speedLimit,
            Double tollCost, Integer dualCarriagewayKm,
            Integer semafori, Double ticketCost) throws Exception {
        ObjectNode root = (ObjectNode) mapper.readTree(Files.newBufferedReader(filePath));
        ArrayNode connections = (ArrayNode) root.get("connections");
        // Find duplicate
        ObjectNode existing = null;
        Iterator<JsonNode> iter = connections.elements();
        while (iter.hasNext()) {
            ObjectNode conn = (ObjectNode) iter.next();
            String t = conn.get("type").asText();
            String s = conn.get("start").asText();
            String e = conn.get("end").asText();
            boolean sameType = t.equals(type);
            boolean sameCities = (s.equals(start) && e.equals(end)) || (s.equals(end) && e.equals(start));
            if (sameType && sameCities) {
                existing = conn;
                break;
            }
        }
        if (existing != null) {
            // Update fields
            existing.put("name", name);
            existing.put("distance", distance);
            existing.put("speedLimit", speedLimit);
            // Remove obsolete fields
            existing.remove("tollCost");
            existing.remove("dualCarriagewayKm");
            existing.remove("semafori");
            existing.remove("ticketCost");
            // Adds the correct one
            if (tollCost != null)
                existing.put("tollCost", tollCost);
            if (dualCarriagewayKm != null)
                existing.put("dualCarriagewayKm", dualCarriagewayKm);
            if (semafori != null)
                existing.put("semafori", semafori);
            if (ticketCost != null)
                existing.put("ticketCost", ticketCost);
            // Save file
            mapper.writerWithDefaultPrettyPrinter().writeValue(Files.newBufferedWriter(filePath), root);
            return true;
        } else {
            // Create new connection
            ObjectNode conn = mapper.createObjectNode();
            conn.put("type", type);
            conn.put("name", name);
            conn.put("start", start);
            conn.put("end", end);
            conn.put("distance", distance);
            conn.put("speedLimit", speedLimit);
            if (tollCost != null)
                conn.put("tollCost", tollCost);
            if (dualCarriagewayKm != null)
                conn.put("dualCarriagewayKm", dualCarriagewayKm);
            if (semafori != null)
                conn.put("semafori", semafori);
            if (ticketCost != null)
                conn.put("ticketCost", ticketCost);
            connections.add(conn);
            // Save file
            mapper.writerWithDefaultPrettyPrinter().writeValue(Files.newBufferedWriter(filePath), root);
            return false;
        }
    }
}
