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
 * Service for adding or updating locations in the map.json file.
 */
public class LocationService {
    private static final String JSON_PATH = "src/main/resources/map.json";
    private ObjectMapper mapper = new ObjectMapper();
    private Path filePath;

    public LocationService() throws Exception {
        Path p = Paths.get(JSON_PATH);
        if (!Files.exists(p)) {
            p = Paths.get("map.json");
        }
        this.filePath = p;
    }

    /**
     * Adds or updates a location. Returns true if updated, false if added.
     * Throws IllegalArgumentException if lat/lon are not valid.
     */
    public boolean addOrUpdateLocation(String name, double latitude, double longitude) throws Exception {
        if (!isValidLatitude(latitude) || !isValidLongitude(longitude)) {
            throw new IllegalArgumentException("Invalid coordinates: lat [-90,90], lon [-180,180]");
        }
        ObjectNode root = (ObjectNode) mapper.readTree(Files.newBufferedReader(filePath));
        ArrayNode locations = (ArrayNode) root.get("locations");
        ObjectNode existing = null;
        Iterator<JsonNode> iter = locations.elements();
        while (iter.hasNext()) {
            ObjectNode loc = (ObjectNode) iter.next();
            if (loc.get("name").asText().equalsIgnoreCase(name)) {
                existing = loc;
                break;
            }
        }
        if (existing != null) {
            // Update coordinates
            ObjectNode coords = (ObjectNode) existing.get("coordinates");
            coords.put("latitude", latitude);
            coords.put("longitude", longitude);
            mapper.writerWithDefaultPrettyPrinter().writeValue(Files.newBufferedWriter(filePath), root);
            return true;
        } else {
            // Create new location
            ObjectNode loc = mapper.createObjectNode();
            loc.put("name", name);
            ObjectNode coords = mapper.createObjectNode();
            coords.put("latitude", latitude);
            coords.put("longitude", longitude);
            loc.set("coordinates", coords);
            locations.add(loc);
            mapper.writerWithDefaultPrettyPrinter().writeValue(Files.newBufferedWriter(filePath), root);
            return false;
        }
    }

    public static boolean isValidLatitude(double lat) {
        return lat >= -90 && lat <= 90;
    }
    public static boolean isValidLongitude(double lon) {
        return lon >= -180 && lon <= 180;
    }
}
