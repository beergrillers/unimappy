package change.it.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

import change.it.domain.Connection;
import change.it.domain.Autostrada;
import change.it.domain.Superstrada;
import change.it.domain.StradaStatale;
import change.it.domain.Location;
import change.it.domain.Coordinates;
import change.it.domain.Traghetto;

/**
 * Utility class for loading and parsing map data from JSON files.
 */
public class MapDataLoader {
    /**
     * Loads the map data from the JSON file.
     *
     * @return the root JsonNode of the map data
     * @throws Exception if the file cannot be read or parsed
     */
    public JsonNode loadMapData() throws Exception {
        try {
            String jsonPath = "src/main/resources/map.json";
            if (!Files.exists(Paths.get(jsonPath))) {
                jsonPath = "map.json";
            }
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readTree(Files.newBufferedReader(Paths.get(jsonPath)));
        } catch (Exception e) {
            showAlert("Errore durante il caricamento dei dati della mappa", e.getMessage());
            throw e;
        }
    }

    /**
     * Parses a connection from a JsonNode and a map of locations.
     *
     * @param connNode     the JsonNode representing the connection
     * @param locationsMap a map of location names to Location objects
     * @return the parsed Connection object
     * @throws IllegalArgumentException if start or end location is not found or
     *                                  type is unknown
     * @throws IllegalStateException    if the connection object could not be
     *                                  created
     */
    public Connection parseConnection(JsonNode connNode, Map<String, Location> locationsMap) {
        try {
            String type = connNode.get("type").asText();
            String startName = connNode.get("start").asText();
            String endName = connNode.get("end").asText();
            Location start = locationsMap.get(startName);
            Location end = locationsMap.get(endName);

            if (start == null || end == null) {
                throw new IllegalArgumentException("Location non trovata: start=" + startName + ", end=" + endName);
            }

            String name = connNode.get("name").asText();
            double distance = connNode.get("distance").asDouble();
            int speedLimit = connNode.get("speedLimit").asInt();

            Connection connection = null;
            switch (type) {
                case "Autostrada":
                    connection = new Autostrada();
                    if (connNode.has("tollCost")) {
                        ((Autostrada) connection).setTollCost(connNode.get("tollCost").asDouble());
                    }
                    break;
                case "Superstrada":
                    connection = new Superstrada();
                    if (connNode.has("dualCarriagewayKm")) {
                        ((Superstrada) connection).setDualCarriagewayKm(connNode.get("dualCarriagewayKm").asInt());
                    }
                    break;
                case "StradaStatale":
                    connection = new StradaStatale();
                    if (connNode.has("semafori")) {
                        ((StradaStatale) connection).setSemafori(connNode.get("semafori").asInt());
                    }
                    break;
                case "Traghetto":
                    connection = new Traghetto();
                    if (connNode.has("ticketCost")) {
                        ((Traghetto) connection).setTicketCost(connNode.get("ticketCost").asDouble());
                    }
                    break;
                default:
                    throw new IllegalArgumentException("Unknown connection type: " + type);
            }

            connection.setStart(start);
            connection.setEnd(end);
            connection.setName(name);
            connection.setDistance(distance);
            connection.setSpeedLimit(speedLimit);

            return connection;
        } catch (IllegalArgumentException | IllegalStateException e) {
            showAlert("Errore durante il parsing della connessione", e.getMessage());
            throw e;
        }
    }

    /**
     * Parses a location from a JsonNode.
     *
     * @param locNode the JsonNode representing the location
     * @return the parsed Location object
     */
    public Location parseLocation(JsonNode locNode) {
        Location location = new Location();
        location.setName(locNode.get("name").asText());

        if (locNode.has("coordinates")) {
            JsonNode coordNode = locNode.get("coordinates");
            Coordinates coordinates = new Coordinates();
            if (coordNode.has("latitude")) {
                coordinates.setLatitude(coordNode.get("latitude").asDouble());
            }
            if (coordNode.has("longitude")) {
                coordinates.setLongitude(coordNode.get("longitude").asDouble());
            }

            location.setCoordinates(coordinates);
        }

        return location;
    }

    /**
     * Returns a list of city names from the map.json file.
     *
     * @return a list of city names
     */
    public static java.util.List<String> getCityNames() {
        java.util.List<String> cityNames = new java.util.ArrayList<>();
        try {
            String jsonPath = "src/main/resources/map.json";
            if (!java.nio.file.Files.exists(java.nio.file.Paths.get(jsonPath))) {
                jsonPath = "map.json";
            }
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode rootNode = mapper
                    .readTree(java.nio.file.Files.newBufferedReader(java.nio.file.Paths.get(jsonPath)));
            if (rootNode != null && rootNode.has("locations")) {
                for (com.fasterxml.jackson.databind.JsonNode loc : rootNode.get("locations")) {
                    if (loc.has("name")) {
                        cityNames.add(loc.get("name").asText());
                    }
                }
            }
        } catch (Exception e) {
            showAlert("Errore durante il recupero dei nomi delle città", e.getMessage());
        }
        return cityNames;
    }

    /**
     * Displays an alert dialog with the specified title and message.
     *
     * @param title   the title of the alert
     * @param message the message to display
     */
    private static void showAlert(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
