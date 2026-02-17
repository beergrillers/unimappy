package change.it.domain;

import java.util.List;

/**
 * Represents a route as a sequence of connections.
 */
public class Route {
    /**
     * List of connections that make up this route.
     */
    private final List<Connection> connections;

    public Route(List<Connection> connections) {
        this.connections = connections;
    }

    /**
     * Returns the list of connections in this route.
     * 
     * @return list of connections
     */
    public List<Connection> getConnections() {
        return connections;
    }

    /**
     * Calculates the total distance of the route by summing connection distances.
     * 
     * @return total distance in kilometers
     */
    public double getTotalDistance() {
        return connections.stream()
                .mapToDouble(Connection::getDistance)
                .sum();
    }

    /**
     * Calculates the total duration of the route.
     * 
     * @return total duration in minutes
     */
    public double getTotalDuration() {
        return connections.stream()
                .mapToDouble(conn -> conn.getDistance() / conn.getSpeedLimit() * 60)
                .sum();
    }

    /**
     * Calculates the total cost of the route.
     * Only Autostrada connections contribute to cost.
     * 
     * @return total toll cost
     */
    public double getTotalCost() {
        return connections.stream()
                .filter(conn -> conn instanceof Autostrada)
                .mapToDouble(conn -> ((Autostrada) conn).getTollCost())
                .sum();
    }
}