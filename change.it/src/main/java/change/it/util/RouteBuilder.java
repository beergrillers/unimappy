package change.it.util;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;

import com.fasterxml.jackson.databind.JsonNode;

import change.it.domain.Location;
import change.it.domain.Route;
import change.it.domain.Connection;

/**
 * Utility class for building routes between locations using Dijkstra's algorithm.
 * Supports shortest, fastest, cheapest, and toll-avoiding routes.
 */
public class RouteBuilder {
    /**
     * Map of city names to Location objects.
     */
    private final Map<String, Location> locationsMap;

    /**
     * Map of city names to lists of outgoing Connection objects.
     */
    private final Map<String, List<Connection>> connectionsMap;

    /**
     * Map of city names to the Connection used in the last route calculation.
     */
    private Map<String, Connection> lastUsedConnection = null;

    /**
     * Root node of the loaded map JSON.
     */
    private JsonNode rootNode;

    /**
     * Utility for loading and parsing map data.
     */
    private MapDataLoader mapDataLoader = new MapDataLoader();

    /**
     * Constructs a RouteBuilder and loads map data from JSON.
     */
    public RouteBuilder() {
        this.locationsMap = new HashMap<>();
        this.connectionsMap = new HashMap<>();

        // Load JSON
        try {
            this.rootNode = mapDataLoader.loadMapData();
        } catch (Exception e) {
            e.printStackTrace();
            this.rootNode = null;
        }

        // Populate locationsMap
        if (rootNode != null && rootNode.has("locations")) {
            for (JsonNode locNode : rootNode.get("locations")) {
                Location location = mapDataLoader.parseLocation(locNode);
                locationsMap.put(location.getName(), location);
            }
        }

        // Populate connectionsMap
        if (rootNode != null && rootNode.has("connections")) {
            for (JsonNode connNode : rootNode.get("connections")) {
                Connection connection = mapDataLoader.parseConnection(connNode, locationsMap);
                String startName = connection.getStart().getName();
                connectionsMap.computeIfAbsent(startName, k -> new ArrayList<>()).add(connection);
                Connection reverse = reversConnection(connection);
                if (reverse != null) {
                    String endName = connection.getEnd().getName();
                    connectionsMap.computeIfAbsent(endName, k -> new ArrayList<>()).add(reverse);
                }
            }
        }

    }

    /**
     * Returns the map of last used connections for the most recent route
     * calculation.
     *
     * @return map of city names to Connection objects
     */
    public Map<String, Connection> getLastUsedConnection() {
        return lastUsedConnection;
    }

    /**
     * Finds a route between two locations using Dijkstra's algorithm.
     * The cost of each connection is determined by the provided cost function.
     *
     * @param startLocation the name of the starting location.
     * @param endLocation   the name of the ending location.
     * @param costFunction  a function that calculates the cost of a connection.
     * @return the calculated route.
     * @throws RouteNotFoundException   if no route is found between the locations.
     * @throws LocationInvalidException if either the start or end location is not
     *                                  valid.
     * @throws SameCityException        if the start and end locations are the same.
     */
    public Route findRoute(String startLocation, String endLocation,
            java.util.function.Function<Connection, Double> costFunction)
            throws RouteNotFoundException, LocationInvalidException, SameCityException {
        // Check invalid locations
        if (!locationsMap.containsKey(startLocation) || !locationsMap.containsKey(endLocation)) {
            throw new LocationInvalidException("Una delle città non è valida.");
        }
        // Check same locations
        if (startLocation.equals(endLocation)) {
            throw new SameCityException("Le città di partenza e arrivo sono uguali.");
        }

        Map<String, Double> costs = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        Map<String, Connection> usedConnection = new HashMap<>();
        Set<String> visited = new HashSet<>();
        PriorityQueue<String> queue = new PriorityQueue<>(Comparator.comparingDouble(costs::get));

        for (String loc : locationsMap.keySet()) {
            costs.put(loc, Double.POSITIVE_INFINITY);
        }
        costs.put(startLocation, 0.0);
        queue.add(startLocation);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (current.equals(endLocation))
                break;
            if (!visited.add(current))
                continue;

            List<Connection> neighbors = connectionsMap.getOrDefault(current, new ArrayList<>());
            for (Connection conn : neighbors) {
                String neighbor = conn.getEnd().getName();
                double cost = costFunction.apply(conn);
                double newCost = costs.get(current) + cost;
                if (newCost < costs.get(neighbor)) {
                    costs.put(neighbor, newCost);
                    previous.put(neighbor, current);
                    usedConnection.put(neighbor, conn);
                    queue.add(neighbor);
                }
            }
        }

        List<Connection> pathConnections = rebuildPath(startLocation, endLocation, previous, usedConnection);
        lastUsedConnection = usedConnection;
        if (pathConnections.isEmpty()) {
            throw new RouteNotFoundException("Nessun percorso trovato tra " + startLocation + " e " + endLocation);
        }
        return new Route(pathConnections);
    }

    /**
     * Reconstructs the path from the 'previous' map created by Dijkstra's
     * algorithm.
     *
     * @param start          the starting location.
     * @param end            the ending location.
     * @param previous       a map from a location to the previous location in the
     *                       path.
     * @param usedConnection a map from a location to the connection used to reach
     *                       it.
     * @return a list of connections representing the path.
     */
    private List<Connection> rebuildPath(String start, String end, Map<String, String> previous,
            Map<String, Connection> usedConnection) {
        List<Connection> pathConnections = new ArrayList<>();
        String step = end;
        while (step != null && previous.containsKey(step)) {
            Connection conn = usedConnection.get(step);
            if (conn != null)
                pathConnections.add(0, conn);
            step = previous.get(step);
        }
        if (RouteBuilderConfig.DEBUG_LOG_PATHS) {
            for (Connection conn : pathConnections) {
                System.out.println("[RouteBuilder] " + conn.getStart().getName() + " -> " + conn.getEnd().getName() +
                        " | tipo=" + conn.getClass().getSimpleName() +
                        " dist=" + conn.getDistance() +
                        " pedaggio=" + conn.getTollCost());
            }
        }
        return pathConnections;
    }

    /**
     * Returns information about the route, including total distance, time, toll
     * cost, and ferry presence.
     *
     * @param route the route to get information about
     * @return a map containing route information (distance, time, tolls, ferry,
     *         etc.)
     */
    public Map<String, Object> getPercorsoInfo(Route route) {
        double distanza = 0.0;
        double tempo = 0.0;
        double pedaggi = 0.0;
        boolean traghetto = false;

        List<Connection> connections = route.getConnections();
        Map<String, Connection> usedConnection = new HashMap<>();

        for (Connection conn : connections) {
            distanza += conn.getDistance();
            tempo += conn.getDistance() / conn.getSpeedLimit();
            pedaggi += conn.getTollCost();
            usedConnection.put(conn.getEnd().getName(), conn);
            String type = conn.getClass().getSimpleName().toLowerCase();
            if (type.contains("traghetto") || type.contains("ferry")) {
                traghetto = true;
            }
        }

        Map<String, Object> info = new HashMap<>();
        info.put("path", connections);
        info.put("distanzaTotale", distanza);
        info.put("tempoTotale", tempo);
        info.put("costoPedaggi", pedaggi);
        info.put("contieneTraghetto", traghetto);
        info.put("usedConnection", usedConnection);
        return info;
    }

    /**
     * Creates a reversed version of a connection, swapping start and end locations.
     *
     * @param original the original connection.
     * @return a new connection with the start and end locations swapped, or null if
     *         an error occurs.
     */
    private Connection reversConnection(Connection original) {
        try {
            Connection reversed = original.getClass().getDeclaredConstructor().newInstance();
            // Swap start and end
            reversed.setStart(original.getEnd());
            reversed.setEnd(original.getStart());
            // Copy common fields
            reversed.setDistance(original.getDistance());
            reversed.setSpeedLimit(original.getSpeedLimit());
            reversed.setName(original.getName());
            // Copy all specific fields via reflection
            for (java.lang.reflect.Method m : original.getClass().getMethods()) {
                if (m.getName().startsWith("get") && m.getParameterCount() == 0 && !m.getName().equals("getStart")
                        && !m.getName().equals("getEnd")
                        && !m.getName().equals("getClass") && !m.getName().equals("getName")
                        && !m.getName().equals("getDistance") && !m.getName().equals("getSpeedLimit")) {
                    String setterName = "set" + m.getName().substring(3);
                    try {
                        java.lang.reflect.Method setter = original.getClass().getMethod(setterName, m.getReturnType());
                        setter.invoke(reversed, m.invoke(original));
                    } catch (Exception ignored) {
                    }
                }
            }
            return reversed;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}

/**
 * Configuration for RouteBuilder debugging.
 */
class RouteBuilderConfig {
    /** Enable to print debug logs for calculated paths. */
    static final boolean DEBUG_LOG_PATHS = false; // set to true to enable path logging
}
